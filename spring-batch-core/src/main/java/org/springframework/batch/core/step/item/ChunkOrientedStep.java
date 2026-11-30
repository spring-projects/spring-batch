/*
 * Copyright 2025-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.core.step.item;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;

import io.micrometer.observation.Observation;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobInterruptedException;
import org.springframework.batch.core.listener.ChunkListener;
import org.springframework.batch.core.listener.CompositeChunkListener;
import org.springframework.batch.core.listener.CompositeItemProcessListener;
import org.springframework.batch.core.listener.CompositeItemReadListener;
import org.springframework.batch.core.listener.CompositeItemWriteListener;
import org.springframework.batch.core.listener.CompositeSkipListener;
import org.springframework.batch.core.listener.ItemProcessListener;
import org.springframework.batch.core.listener.ItemReadListener;
import org.springframework.batch.core.listener.ItemWriteListener;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.core.observability.BatchMetrics;
import org.springframework.batch.core.observability.jfr.events.step.chunk.ChunkScanEvent;
import org.springframework.batch.core.observability.jfr.events.step.chunk.ChunkTransactionEvent;
import org.springframework.batch.core.observability.jfr.events.step.chunk.ChunkWriteEvent;
import org.springframework.batch.core.observability.jfr.events.step.chunk.ItemProcessEvent;
import org.springframework.batch.core.observability.jfr.events.step.chunk.ItemReadEvent;
import org.springframework.batch.core.scope.context.JobSynchronizationManager;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.AbstractStep;
import org.springframework.batch.core.step.FatalStepExecutionException;
import org.springframework.batch.core.step.StepInterruptionPolicy;
import org.springframework.batch.core.step.ThreadStepInterruptionPolicy;
import org.springframework.batch.core.step.skip.NeverSkipItemSkipPolicy;
import org.springframework.batch.core.step.skip.NonSkippableProcessException;
import org.springframework.batch.core.step.skip.NonSkippableReadException;
import org.springframework.batch.core.step.skip.NonSkippableWriteException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemStream;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.CompositeItemStream;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryListener;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.core.retry.Retryable;
import org.springframework.core.retry.support.CompositeRetryListener;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.interceptor.DefaultTransactionAttribute;
import org.springframework.transaction.interceptor.TransactionAttribute;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;
import org.springframework.util.backoff.BackOff;

import static org.springframework.batch.core.BatchConstants.BATCH_STEP_TYPE;
import static org.springframework.batch.core.observability.BatchMetrics.METRICS_PREFIX;

/**
 * Step implementation for the chunk-oriented processing model. This class also supports
 * faut-tolerance features (retry and skip) as well as concurrent item processing when a
 * {@link AsyncTaskExecutor} is provided.
 *
 * @param <I> type of input items
 * @param <O> type of output items
 * @author Mahmoud Ben Hassine
 * @author Andrey Litvitski
 * @author xeounxzxu
 * @author Minchul Son
 * @author Yanming Zhou
 * @author Taeik Lim
 * @author Kim ByeongChang
 * @author WooSeung Kim
 * @author Gabriel Hall
 * @since 6.0
 */
public class ChunkOrientedStep<I, O> extends AbstractStep {

	private static final Log logger = LogFactory.getLog(ChunkOrientedStep.class.getName());

	/*
	 * Execution context key holding the number of reads, since the reader checkpoint
	 * saved in the execution context, whose outcome has already been committed while a
	 * chunk was being scanned, see #doExecute.
	 */
	private static final String CHUNK_SCAN_OFFSET = "batch.chunkScanOffset";

	/*
	 * Step Input / Output parameters
	 */
	private final ItemReader<? extends I> itemReader;

	private final CompositeItemReadListener<I> compositeItemReadListener = new CompositeItemReadListener<>();

	@SuppressWarnings("unchecked")
	private ItemProcessor<? super I, ? extends O> itemProcessor = item -> (O) item;

	private final CompositeItemProcessListener<I, O> compositeItemProcessListener = new CompositeItemProcessListener<>();

	private final ItemWriter<? super O> itemWriter;

	private final CompositeItemWriteListener<O> compositeItemWriteListener = new CompositeItemWriteListener<>();

	/*
	 * Step state / interruption parameters
	 */
	private final CompositeItemStream compositeItemStream = new CompositeItemStream();

	/*
	 * The registered streams, split into item readers and other streams. During scanning,
	 * reader checkpoints are preserved while updates from non-reader streams are
	 * persisted, see #updateStreamsWhileScanning.
	 */
	private final CompositeItemStream readerItemStream = new CompositeItemStream();

	private final CompositeItemStream nonReaderItemStream = new CompositeItemStream();

	private StepInterruptionPolicy interruptionPolicy = new ThreadStepInterruptionPolicy();

	/*
	 * Transaction related parameters
	 */
	private PlatformTransactionManager transactionManager = new ResourcelessTransactionManager();

	private TransactionAttribute transactionAttribute = new DefaultTransactionAttribute();

	private TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager, transactionAttribute);

	/*
	 * Chunk related parameters
	 */
	private final int chunkSize;

	private final ThreadLocal<ChunkTracker<I, O>> chunkTracker = ThreadLocal.withInitial(ChunkTracker::create);

	private final CompositeChunkListener<I, O> compositeChunkListener = new CompositeChunkListener<>();

	/*
	 * Fault-tolerance parameters
	 */
	private boolean faultTolerant = false;

	private boolean processorTransactional = true;

	private RetryPolicy retryPolicy = throwable -> false;

	private final RetryTemplate retryTemplate = new RetryTemplate();

	private final RetryTemplate chunkWriteRetryTemplate = new RetryTemplate();

	private final CompositeRetryListener compositeRetryListener = new CompositeRetryListener();

	private SkipPolicy skipPolicy = new NeverSkipItemSkipPolicy();

	private final CompositeSkipListener<I, O> compositeSkipListener = new CompositeSkipListener<>();

	/*
	 * Concurrency parameters
	 */
	private @Nullable AsyncTaskExecutor taskExecutor;

	/**
	 * Create a new {@link ChunkOrientedStep}.
	 * @param name the name of the step
	 * @param chunkSize the size of the chunk to process
	 * @param itemReader the item reader to read items
	 * @param itemWriter the item writer to write items
	 * @param jobRepository the job repository to use for this step
	 */
	public ChunkOrientedStep(String name, int chunkSize, ItemReader<? extends I> itemReader,
			ItemWriter<? super O> itemWriter, JobRepository jobRepository) {
		super(jobRepository);
		this.chunkSize = chunkSize;
		this.itemReader = itemReader;
		this.itemWriter = itemWriter;
		setName(name);
	}

	/**
	 * Set the item processor to use for processing items.
	 * @param itemProcessor the item processor to set
	 */
	public void setItemProcessor(ItemProcessor<? super I, ? extends O> itemProcessor) {
		Assert.notNull(itemProcessor, "Item processor must not be null");
		this.itemProcessor = itemProcessor;
	}

	/**
	 * Set the step interruption policy to use for checking if the step should be
	 * interrupted. Checked at chunk boundaries. Defaults to
	 * {@link ThreadStepInterruptionPolicy}.
	 */
	public void setInterruptionPolicy(StepInterruptionPolicy interruptionPolicy) {
		Assert.notNull(interruptionPolicy, "Interruption policy must not be null");
		this.interruptionPolicy = interruptionPolicy;
	}

	/**
	 * Register an {@link ItemStream} with this step. The stream will be opened and closed
	 * as part of the step's lifecycle.
	 * @param stream the item stream to register
	 */
	public void registerItemStream(ItemStream stream) {
		Assert.notNull(stream, "Item stream must not be null");
		this.compositeItemStream.register(stream);
		if (stream instanceof ItemReader<?>) {
			this.readerItemStream.register(stream);
		}
		else {
			this.nonReaderItemStream.register(stream);
		}
	}

	/**
	 * Set the {@link ItemReadListener} to be notified of item read events.
	 * @param itemReadListener the item read listener to set
	 */
	public void registerItemReadListener(ItemReadListener<I> itemReadListener) {
		Assert.notNull(itemReadListener, "Item read listener must not be null");
		this.compositeItemReadListener.register(itemReadListener);
	}

	/**
	 * Set the {@link ItemProcessListener} to be notified of item processing events.
	 * @param itemProcessListener the item process listener to set
	 */
	public void registerItemProcessListener(ItemProcessListener<I, O> itemProcessListener) {
		Assert.notNull(itemProcessListener, "Item process listener must not be null");
		this.compositeItemProcessListener.register(itemProcessListener);
	}

	/**
	 * Set the {@link ItemWriteListener} to be notified of item write events.
	 * @param itemWriteListener the item write listener to set
	 */
	public void registerItemWriteListener(ItemWriteListener<O> itemWriteListener) {
		Assert.notNull(itemWriteListener, "Item write listener must not be null");
		this.compositeItemWriteListener.register(itemWriteListener);
	}

	/**
	 * Set the {@link ChunkListener} to be notified of chunk processing events.
	 * @param chunkListener the chunk listener to set
	 */
	public void registerChunkListener(ChunkListener<I, O> chunkListener) {
		Assert.notNull(chunkListener, "Chunk listener must not be null");
		this.compositeChunkListener.register(chunkListener);
	}

	/**
	 * Set the {@link PlatformTransactionManager} to use for the chunk-oriented tasklet.
	 * Defaults to a {@link ResourcelessTransactionManager}.
	 * @param transactionManager a transaction manager set, must not be null.
	 */
	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		Assert.notNull(transactionManager, "Transaction manager must not be null");
		this.transactionManager = transactionManager;
	}

	/**
	 * Set the transaction attribute for this step.
	 * @param transactionAttribute the transaction attribute to set
	 */
	public void setTransactionAttribute(TransactionAttribute transactionAttribute) {
		Assert.notNull(transactionAttribute, "Transaction attribute must not be null");
		this.transactionAttribute = transactionAttribute;
	}

	/**
	 * Mark this step as fault-tolerant. When set to true, the step will handle retrying
	 * and skipping items that failed according to the configured retry and skip policies.
	 * If set to false, any exception during item processing will cause the step to fail
	 * immediately.
	 * @param faultTolerant true to enable fault-tolerant processing, false otherwise
	 */
	public void setFaultTolerant(boolean faultTolerant) {
		this.faultTolerant = faultTolerant;
	}

	/**
	 * Set whether the {@link ItemProcessor} is transactional. Defaults to {@code true},
	 * which means that the processor is re-invoked for every item that is re-attempted
	 * during chunk scanning (ie after a write failure has rolled back the chunk
	 * transaction). Set this flag to {@code false} to cache the results of item
	 * processing and re-use them during chunk scanning instead.
	 * <p>
	 * Only set this flag to {@code false} if the output of the processor is safe to write
	 * again after a failed, rolled back write. This is typically not the case for items
	 * that the writer mutates, like JPA entities: a failed flush can leave the entity in
	 * a state that makes the next write attempt fail with an unrelated exception.
	 * @param processorTransactional {@code true} to re-invoke the processor during chunk
	 * scanning (the default), {@code false} to re-use the cached processor output
	 * @since 6.0.6
	 */
	public void setProcessorTransactional(boolean processorTransactional) {
		this.processorTransactional = processorTransactional;
	}

	/**
	 * Set the {@link AsyncTaskExecutor} to use for processing items asynchronously.
	 * @param asyncTaskExecutor the asynchronous task executor to set
	 */
	public void setTaskExecutor(AsyncTaskExecutor asyncTaskExecutor) {
		Assert.notNull(asyncTaskExecutor, "Task executor must not be null");
		this.taskExecutor = asyncTaskExecutor;
	}

	/**
	 * Set the {@link RetryPolicy} for this step.
	 * @param retryPolicy the retry policy to set
	 */
	public void setRetryPolicy(RetryPolicy retryPolicy) {
		Assert.notNull(retryPolicy, "Retry policy must not be null");
		this.retryPolicy = retryPolicy;
	}

	/**
	 * Register a {@link RetryListener} to be notified of item retry events.
	 * @param retryListener the retry listener to register
	 */
	public void registerRetryListener(RetryListener retryListener) {
		Assert.notNull(retryListener, "Retry listener must not be null");
		this.compositeRetryListener.addListener(retryListener);
	}

	/**
	 * Set the skip policy for this step. The skip policy will be used to determine
	 * whether an item should be skipped or not when an exception occurs during item
	 * processing.
	 * @param skipPolicy the skip policy to set. Defaults to
	 * {@link NeverSkipItemSkipPolicy}.
	 */
	public void setSkipPolicy(SkipPolicy skipPolicy) {
		Assert.notNull(skipPolicy, "Skip policy must not be null");
		this.skipPolicy = skipPolicy;
	}

	/**
	 * register a {@link SkipListener} to be notified of item skip events.
	 * @param skipListener the skip listener to register
	 */
	public void registerSkipListener(SkipListener<? super I, ? super O> skipListener) {
		Assert.notNull(skipListener, "Skip listener must not be null");
		this.compositeSkipListener.register(skipListener);
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		super.afterPropertiesSet();
		Assert.isTrue(this.chunkSize > 0, "Chunk size must be greater than 0");
		if (this.itemReader instanceof ItemStream itemStream) {
			registerItemStream(itemStream);
		}
		if (this.itemWriter instanceof ItemStream itemStream) {
			registerItemStream(itemStream);
		}
		if (this.itemProcessor instanceof ItemStream itemStream) {
			registerItemStream(itemStream);
		}
		this.transactionTemplate = new TransactionTemplate(this.transactionManager, this.transactionAttribute);
		if (this.faultTolerant) {
			this.retryTemplate.setRetryPolicy(this.retryPolicy);
			this.retryTemplate.setRetryListener(this.compositeRetryListener);
			this.chunkWriteRetryTemplate.setRetryPolicy(new ChunkWriteRetryPolicy(this.retryPolicy));
			this.chunkWriteRetryTemplate.setRetryListener(this.compositeRetryListener);
		}
	}

	@Override
	protected void open(ExecutionContext executionContext) throws Exception {
		this.compositeItemStream.open(executionContext);
		this.chunkTracker.get().init();
		positionReaderAfterScannedItems(executionContext);
	}

	/*
	 * If the previous execution failed while scanning a chunk, the reader checkpoint
	 * saved in the execution context precedes that chunk, and the scan offset is the
	 * number of reads since that checkpoint whose outcome (item written or skipped, read
	 * skipped) was committed before the failure. Those reads are replayed and their items
	 * discarded, so that the restart resumes with the first item that was not processed.
	 * The checkpoint itself does not move until the next commit that persists the reader
	 * state, so the replayed reads remain counted from it. Replayed reads go through the
	 * same retry and skip policies as in the previous execution: a read that is skipped
	 * again consumes one read of the offset, as it did then, while a failure that cannot
	 * be skipped fails the restart.
	 */
	private void positionReaderAfterScannedItems(ExecutionContext executionContext) throws Exception {
		if (!executionContext.containsKey(CHUNK_SCAN_OFFSET)) {
			return;
		}
		int offset = executionContext.getInt(CHUNK_SCAN_OFFSET);
		if (logger.isDebugEnabled()) {
			logger.debug("Positioning reader after " + offset + " already scanned reads of the chunk being scanned");
		}
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		for (int i = 0; i < offset; i++) {
			try {
				if (doRead() == null) {
					return;
				}
			}
			catch (RetryException exception) {
				Throwable cause = exception.getCause();
				if (!(this.faultTolerant && this.skipPolicy.shouldSkip(cause, -1))) {
					throw new ItemStreamException(
							"Unable to position the reader after the " + offset + " already scanned reads", cause);
				}
			}
			tracker.recordRead();
		}
	}

	@Override
	protected void close(ExecutionContext executionContext) throws Exception {
		this.chunkTracker.get().reset();
		this.compositeItemStream.close();
	}

	@Override
	protected void doExecute(StepExecution stepExecution) throws Exception {
		stepExecution.getExecutionContext().put(BATCH_STEP_TYPE, this.getClass().getName());
		while (this.chunkTracker.get().moreItems() && !interrupted(stepExecution)) {
			if (this.faultTolerant && !this.chunkTracker.get().isScanMode()) {
				processNextChunkWithRetry(stepExecution);
			}
			else {
				processNextChunkInTransaction(stepExecution);
			}
			// a scanned item skipped on write is rolled back with its transaction, so the
			// skip is committed in a new transaction, as if the item had been written:
			// otherwise, a restart after the step ended (or the JVM crashed) before the
			// next commit would process the skipped item again
			ChunkTracker<I, O> tracker = this.chunkTracker.get();
			if (tracker.consumeScannedItemSkip()) {
				this.transactionTemplate.executeWithoutResult(transactionStatus -> {
					markUnknownIfOutcomeIsUnknown(stepExecution);
					restoreStateIfNotCommitted(stepExecution, StepExecutionState.of(stepExecution));
					if (!tracker.isScanMode()) {
						stepExecution.incrementCommitCount();
					}
					saveState(stepExecution, tracker, true);
				});
			}
		}
	}

	/*
	 * Process the next chunk in its own transaction.
	 */
	private void processNextChunkInTransaction(StepExecution stepExecution) {
		this.transactionTemplate.executeWithoutResult(transactionStatus -> {
			ChunkTransactionEvent chunkTransactionEvent = new ChunkTransactionEvent(stepExecution.getStepName(),
					stepExecution.getId());
			chunkTransactionEvent.begin();
			markUnknownIfOutcomeIsUnknown(stepExecution);
			restoreStateIfNotCommitted(stepExecution, StepExecutionState.of(stepExecution));
			StepContribution contribution = stepExecution.createStepContribution();
			ChunkTracker<I, O> tracker = this.chunkTracker.get();
			boolean scanning = tracker.isScanMode();
			processNextChunk(transactionStatus, contribution, stepExecution);

			// Skip update during rollback to avoid OptimisticLockingFailureException
			if (transactionStatus.isRollbackOnly()) {
				// Explicitly mark as locally rollback-only to prevent
				// UnexpectedRollbackException when the transaction manager
				// (eg JpaTransactionManager) has marked it as globally rollback-only
				// (eg after a JPA flush failure) but not locally rollback-only.
				transactionStatus.setRollbackOnly();
				chunkTransactionEvent.transactionStatus = BatchMetrics.STATUS_ROLLED_BACK;
				chunkTransactionEvent.commit();
				return;
			}

			saveState(stepExecution, tracker, scanning);
			chunkTransactionEvent.transactionStatus = BatchMetrics.STATUS_COMMITTED;
			chunkTransactionEvent.commit();
		});
	}

	/*
	 * Retry a failed chunk write in a new transaction, so that failed attempts are rolled
	 * back. When the retry is exhausted, scan the chunk if the failure is skippable.
	 */
	private void processNextChunkWithRetry(StepExecution stepExecution) throws Exception {
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		Retryable<Void> chunkWrite = new Retryable<>() {
			@Override
			public Void execute() throws Throwable {
				processNextChunkInTransaction(stepExecution);
				Throwable writeFailure = tracker.consumeWriteFailure();
				if (writeFailure != null) {
					throw writeFailure;
				}
				return null;
			}

			@Override
			public String getName() {
				return "Retryable write operation";
			}
		};
		try {
			this.chunkWriteRetryTemplate.execute(chunkWrite);
		}
		catch (RetryException retryException) {
			Throwable cause = retryException.getCause();
			if (!tracker.isWriteFailure(cause)) {
				// the chunk failed before or after the write
				if (cause instanceof Error error) {
					throw error;
				}
				throw (RuntimeException) Objects.requireNonNull(cause);
			}
			List<ScanItem<I, O>> failedItems = Objects.requireNonNull(tracker.getWriteRetryItems());
			long pendingFilterCount = tracker.getPendingFilterCount();
			if (this.skipPolicy.shouldSkip(cause, -1)) {
				if (logger.isDebugEnabled()) {
					logger.debug("Chunk write failed with a skippable exception, entering scan mode "
							+ "for next transaction", cause);
				}
				tracker.enterScanMode(failedItems, pendingFilterCount);
				return;
			}
			logger.error("Chunk write failed with an exception that cannot be skipped", cause);
			throw new FatalStepExecutionException("Unable to process chunk", retryException);
		}
		finally {
			tracker.writeRetryCompleted();
		}
	}

	/*
	 * Save the state of the streams and of the step execution for a commit.
	 */
	private void saveState(StepExecution stepExecution, ChunkTracker<I, O> tracker, boolean scanning) {
		// Items filtered out before scanning are not queued for reprocessing. Commit
		// their count with the first successfully persisted scan checkpoint.
		stepExecution.setFilterCount(stepExecution.getFilterCount() + tracker.getPendingFilterCount());
		ExecutionContext executionContext = stepExecution.getExecutionContext();
		// Both terms are required: the transaction must have re-attempted a scanned item
		// (scanning), and the scan must still have items pending (isScanMode). The
		// transaction that commits the last scanned item (or its skip) leaves scan mode,
		// and at that point the whole chunk is settled and the reader sits exactly at its
		// end, so that commit takes a regular checkpoint and clears the offset rather
		// than
		// recording one.
		if (scanning && tracker.isScanMode()) {
			updateStreamsWhileScanning(executionContext, tracker);
		}
		else {
			this.compositeItemStream.update(executionContext);
			executionContext.remove(CHUNK_SCAN_OFFSET);
			tracker.readerCheckpointSaved();
		}
		getJobRepository().updateExecutionContext(stepExecution);
		getJobRepository().update(stepExecution);
	}

	/*
	 * Mark the step execution as UNKNOWN if the outcome of the current transaction is
	 * unknown (for example, because its commit or its rollback fails), whether or not the
	 * state of the step has been saved in it: the items of that transaction may or may
	 * not have been written, so the step must not be restarted without a manual
	 * intervention. The step is also asked to terminate, so that a flow does not go on
	 * with the next step as if this one had failed.
	 */
	private void markUnknownIfOutcomeIsUnknown(StepExecution stepExecution) {
		registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_UNKNOWN) {
					logger.error("Chunk transaction ended with an unknown outcome, the step execution is marked as "
							+ BatchStatus.UNKNOWN);
					stepExecution.upgradeStatus(BatchStatus.UNKNOWN);
					stepExecution.setTerminateOnly();
				}
			}
		});
	}

	/*
	 * Restore the step execution to its state before the current transaction if that
	 * transaction is not committed: for example, because processing, writing, a chunk
	 * listener, saving stream state, a beforeCommit synchronization, or the commit fails.
	 * Otherwise, the step execution would keep the version, the counts and the execution
	 * context saved in a transaction that was rolled back: the version would make saving
	 * the step execution fail when the step ends, and the execution context, if saved,
	 * would make a restart skip the items of that transaction.
	 */
	private void restoreStateIfNotCommitted(StepExecution stepExecution, StepExecutionState stateBeforeTransaction) {
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_COMMITTED) {
					tracker.filtersCommitted();
					return;
				}
				if (logger.isDebugEnabled()) {
					logger.debug("Chunk transaction not committed, "
							+ "restoring the step execution to its state before the transaction");
				}
				stateBeforeTransaction.restore(stepExecution);
				stepExecution.incrementRollbackCount();
			}
		});
	}

	/*
	 * Register a synchronization with the current transaction, unless synchronization is
	 * not active (for example, if the transaction manager is configured to never
	 * synchronize transactions).
	 */
	private static void registerSynchronization(TransactionSynchronization synchronization) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(synchronization);
		}
	}

	/*
	 * Update the streams for a commit made while a chunk is being scanned. The reader has
	 * already read the whole chunk, but only part of it is committed, so the advanced
	 * reader state must not be persisted. The reader streams are updated with an empty
	 * execution context that is discarded, which tells whether the reader keeps restart
	 * state at all: - if it does, the checkpoint in the execution context is left as is,
	 * and the number of reads since that checkpoint whose outcome is committed is saved
	 * as the scan offset, so that a restart resumes right after them; - if it does not
	 * (typically a reader with saveState(false) relying on a process indicator), the
	 * reader is restarted from its own state and must not be offset. Either way, the
	 * reader streams are updated once, as in any other commit.
	 */
	private void updateStreamsWhileScanning(ExecutionContext executionContext, ChunkTracker<I, O> tracker) {
		ExecutionContext readerState = new ExecutionContext();
		this.readerItemStream.update(readerState);
		this.nonReaderItemStream.update(executionContext);
		if (readerState.isEmpty()) {
			executionContext.remove(CHUNK_SCAN_OFFSET);
		}
		else {
			executionContext.putInt(CHUNK_SCAN_OFFSET, tracker.getLastScannedReadPosition());
		}
	}

	private void processNextChunk(TransactionStatus status, StepContribution contribution,
			StepExecution stepExecution) {
		if (isConcurrent()) {
			processChunkConcurrently(status, contribution, stepExecution);
		}
		else {
			processChunkSequentially(status, contribution, stepExecution);
		}
	}

	private void processChunkConcurrently(TransactionStatus status, StepContribution contribution,
			StepExecution stepExecution) {
		Assert.state(this.taskExecutor != null, "TaskExecutor must not be null");
		List<Future<@Nullable O>> itemProcessingTasks = new ArrayList<>();
		List<I> inputItems = new ArrayList<>();
		List<ScanItem<I, O>> scanItems = new ArrayList<>();
		Chunk<O> processedChunk = new Chunk<>();
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		boolean scanning = tracker.isScanMode();

		try {
			if (scanning) {
				logger.debug("Executing scan in new transaction after rollback");
				ScanItem<I, O> scanItem = tracker.pollNextScanItem();
				if (scanItem != null) {
					ChunkScanEvent chunkScanEvent = new ChunkScanEvent(stepExecution.getStepName(),
							stepExecution.getId());
					chunkScanEvent.begin();
					// no chunk listener callbacks here: ChunkListener is not called in
					// concurrent steps
					scan(scanItem, contribution, status);
					chunkScanEvent.skipCount = contribution.getSkipCount();
					chunkScanEvent.commit();
				}
				if (!tracker.hasPendingScanItems()) {
					logger.debug("Chunk scan completed");
					tracker.exitScanMode();
					// A skip on write is committed and counted in a separate transaction.
					if (!status.isRollbackOnly()) {
						stepExecution.incrementCommitCount();
					}
				}
				return;
			}

			@Nullable List<ScanItem<I, O>> writeRetryItems = tracker.getWriteRetryItems();
			if (writeRetryItems != null) {
				logger.debug("Retrying chunk write in new transaction after rollback");
				// re-processed in the current thread, as during a scan
				processedChunk = reprocessChunk(writeRetryItems, contribution, scanItems);
				writeChunk(processedChunk, scanItems, contribution, status);
				stepExecution.incrementCommitCount();
				return;
			}

			// read items and submit concurrent item processing tasks
			List<Integer> readPositions = new ArrayList<>();
			for (int i = 0; i < this.chunkSize && this.chunkTracker.get().moreItems(); i++) {
				I item = readItem(contribution);
				if (item != null) {
					inputItems.add(item);
					readPositions.add(tracker.getReadsSinceCheckpoint());
					Future<@Nullable O> itemProcessingFuture = this.taskExecutor.submit(() -> {
						try {
							StepSynchronizationManager.register(stepExecution);
							JobSynchronizationManager.register(stepExecution.getJobExecution());
							return processItem(item, contribution);
						}
						finally {
							JobSynchronizationManager.close();
							StepSynchronizationManager.close();
						}
					});
					itemProcessingTasks.add(itemProcessingFuture);
				}
			}
			// exclude empty chunks (when the total items is a multiple of the chunk size)
			if (itemProcessingTasks.isEmpty()) {
				return;
			}

			// collect processed items, keeping track of the input item each output item
			// was produced from, so that it can be re-processed during a chunk scan
			for (int i = 0; i < itemProcessingTasks.size(); i++) {
				O processedItem = itemProcessingTasks.get(i).get();
				if (processedItem != null) {
					processedChunk.add(processedItem);
					scanItems.add(new ScanItem<>(inputItems.get(i), processedItem, readPositions.get(i)));
				}
			}

			// write processed items
			writeChunk(processedChunk, scanItems, contribution, status);
			stepExecution.incrementCommitCount();
		}
		catch (InterruptedException e) {
			status.setRollbackOnly();
			stepExecution.incrementRollbackCount();
			// thrown by the writer: retried or scanned by processNextChunkWithRetry()
			if (!scanning && tracker.hasWriteFailure()) {
				return;
			}
			stepExecution.setTerminateOnly();
			itemProcessingTasks.forEach(task -> task.cancel(true));
			Thread.currentThread().interrupt();
			logger.info("Step interrupted while processing chunk");
		}
		catch (Exception e) {
			status.setRollbackOnly();
			stepExecution.incrementRollbackCount();

			// retried or scanned in a new transaction by processNextChunkWithRetry()
			if (!scanning && tracker.hasWriteFailure()) {
				logger.debug("Chunk transaction rolled back after a write failure");
				return;
			}

			logger.error("Rolling back chunk transaction", e);

			// a scan attempt itself failed: the pending item has already been polled off
			// the scan queue, so carrying on would silently lose it. Fail the step
			// instead, leaving the job restartable.
			if (scanning) {
				tracker.exitScanMode();
				throw new FatalStepExecutionException("Unable to process chunk during scan", e);
			}

			throw new FatalStepExecutionException("Unable to process chunk", e);
		}
		finally {
			stepExecution.apply(contribution);
		}
	}

	private void processChunkSequentially(TransactionStatus status, StepContribution contribution,
			StepExecution stepExecution) {
		Chunk<I> inputChunk;
		Chunk<O> processedChunk = new Chunk<>();
		List<ScanItem<I, O>> scanItems = new ArrayList<>();
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		boolean scanning = tracker.isScanMode();

		try {
			if (scanning) {
				logger.debug("Executing scan in new transaction after rollback");
				ScanItem<I, O> scanItem = tracker.pollNextScanItem();
				if (scanItem != null) {
					ChunkScanEvent chunkScanEvent = new ChunkScanEvent(stepExecution.getStepName(),
							stepExecution.getId());
					chunkScanEvent.begin();
					compositeChunkListener.beforeChunk(new Chunk<>(scanItem.input()));
					Chunk<O> singleItemChunk = scan(scanItem, contribution, status);
					if (!status.isRollbackOnly()) {
						compositeChunkListener.afterChunk(singleItemChunk);
					}
					chunkScanEvent.skipCount = contribution.getSkipCount();
					chunkScanEvent.commit();
				}
				if (!tracker.hasPendingScanItems()) {
					logger.debug("Chunk scan completed");
					tracker.exitScanMode();
					// A skip on write is committed and counted in a separate transaction.
					if (!status.isRollbackOnly()) {
						stepExecution.incrementCommitCount();
					}
				}
				return;
			}

			@Nullable List<ScanItem<I, O>> writeRetryItems = tracker.getWriteRetryItems();
			if (writeRetryItems != null) {
				logger.debug("Retrying chunk write in new transaction after rollback");
				compositeChunkListener.beforeChunk(new Chunk<>(writeRetryItems.stream().map(ScanItem::input).toList()));
				processedChunk = reprocessChunk(writeRetryItems, contribution, scanItems);
			}
			else {
				List<Integer> readPositions = new ArrayList<>();
				inputChunk = readChunk(contribution, readPositions);
				if (inputChunk.isEmpty()) {
					return;
				}
				compositeChunkListener.beforeChunk(inputChunk);
				processedChunk = processChunk(inputChunk, readPositions, contribution, scanItems);
			}
			writeChunk(processedChunk, scanItems, contribution, status);
			compositeChunkListener.afterChunk(processedChunk);
			stepExecution.incrementCommitCount();
		}
		catch (Exception e) {
			status.setRollbackOnly();
			stepExecution.incrementRollbackCount();

			// retried or scanned in a new transaction by processNextChunkWithRetry()
			if (!scanning && tracker.hasWriteFailure()) {
				notifyChunkError(e, processedChunk);
				logger.debug("Chunk transaction rolled back after a write failure");
				return;
			}

			logger.error("Rolling back chunk transaction", e);

			// a scan attempt itself failed: the pending item has already been polled off
			// the scan queue, so carrying on would silently lose it. Fail the step
			// instead, leaving the job restartable. Failures of the scanned item itself
			// have already been reported to the chunk listener by scan().
			if (scanning) {
				tracker.exitScanMode();
				throw new FatalStepExecutionException("Unable to process chunk during scan", e);
			}

			notifyChunkError(e, processedChunk);
			throw new FatalStepExecutionException("Unable to process chunk", e);
		}
		finally {
			stepExecution.apply(contribution);
		}
	}

	/*
	 * Report a chunk failure to the chunk listener. The listener is never called with an
	 * empty chunk: a failure that happens before any item was processed (a read failure,
	 * for example) has no processed chunk to report and is signalled by the read or
	 * process listeners instead. The listener is not called in concurrent steps either.
	 */
	private void notifyChunkError(Exception exception, Chunk<O> processedChunk) {
		if (!isConcurrent() && !processedChunk.isEmpty()) {
			this.compositeChunkListener.onChunkError(exception, processedChunk);
		}
	}

	/*
	 * Check if the step has been interrupted either internally via user defined policy or
	 * externally via job operator. This will be checked at chunk boundaries.
	 */
	private boolean interrupted(StepExecution stepExecution) {
		// check internal interruption via user defined policy
		try {
			this.interruptionPolicy.checkInterrupted(stepExecution);
		}
		catch (JobInterruptedException exception) {
			stepExecution.setTerminateOnly();
			return true;
		}
		// check external interruption via job operator
		return stepExecution.isTerminateOnly();
	}

	/*
	 * Read the next chunk. The position of each item, in terms of reads that returned an
	 * item or were skipped (a read that succeeds after being retried counts once) since
	 * the reader checkpoint saved in the execution context, is added to readPositions so
	 * that a restart after a failure during a scan of this chunk can resume right after
	 * the items whose outcome was committed.
	 */
	private Chunk<I> readChunk(StepContribution contribution, List<Integer> readPositions) throws Exception {
		Chunk<I> chunk = new Chunk<>();
		ChunkTracker<I, O> tracker = this.chunkTracker.get();
		for (int i = 0; i < chunkSize && tracker.moreItems(); i++) {
			I item = readItem(contribution);
			if (item != null) {
				chunk.add(item);
				readPositions.add(tracker.getReadsSinceCheckpoint());
			}
		}
		return chunk;
	}

	private @Nullable I readItem(StepContribution contribution) throws Exception {
		ItemReadEvent itemReadEvent = new ItemReadEvent(contribution.getStepExecution().getStepName(),
				contribution.getStepExecution().getId());
		String fullyQualifiedMetricName = BatchMetrics.METRICS_PREFIX + "item.read";
		Observation observation = Observation.createNotStarted(fullyQualifiedMetricName, this.observationRegistry)
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".job.name",
					contribution.getStepExecution().getJobExecution().getJobInstance().getJobName())
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".step.name",
					contribution.getStepExecution().getStepName())
			.start();
		itemReadEvent.begin();
		I item = null;
		try (var scope = observation.openScope()) {
			this.compositeItemReadListener.beforeRead();
			item = doRead();
			if (item == null) {
				this.chunkTracker.get().reset();
			}
			else {
				contribution.incrementReadCount();
				this.chunkTracker.get().recordRead();
				this.compositeItemReadListener.afterRead(item);
			}
			itemReadEvent.itemReadStatus = BatchMetrics.STATUS_SUCCESS;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_SUCCESS);
		}
		catch (Exception exception) {
			this.compositeItemReadListener.onReadError(exception);
			if (this.faultTolerant && exception instanceof RetryException retryException) {
				doSkipInRead(retryException, contribution);
				// unlike the read count reported on the contribution, a skipped read
				// still counts here: it moved the reader past its input, so a restart
				// has to replay it to land on the same item
				this.chunkTracker.get().recordRead();
			}
			else {
				throw exception;
			}
			itemReadEvent.itemReadStatus = BatchMetrics.STATUS_FAILURE;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_FAILURE);
			observation.error(exception);
		}
		finally {
			itemReadEvent.commit();
			observation.stop();
		}
		return item;
	}

	private @Nullable I doRead() throws Exception {
		if (this.faultTolerant) {
			Retryable<@Nullable I> retryableRead = new Retryable<@Nullable I>() {
				@Override
				public @Nullable I execute() throws Throwable {
					return itemReader.read();
				}

				@Override
				public String getName() {
					return "Retryable read operation";
				}
			};
			return this.retryTemplate.execute(retryableRead);
		}
		else {
			return this.itemReader.read();
		}
	}

	private void doSkipInRead(RetryException retryException, StepContribution contribution) {
		Throwable cause = retryException.getCause();
		if (this.skipPolicy.shouldSkip(cause, contribution.getStepSkipCount())) {
			this.compositeSkipListener.onSkipInRead(cause);
			contribution.incrementReadSkipCount();
		}
		else {
			throw new NonSkippableReadException("Skip policy rejected skipping item", cause);
		}
	}

	private Chunk<O> processChunk(Chunk<I> chunk, List<Integer> readPositions, StepContribution contribution,
			List<ScanItem<I, O>> scanItems) throws Exception {
		Chunk<O> processedChunk = new Chunk<>();
		List<I> items = chunk.getItems();
		for (int i = 0; i < items.size(); i++) {
			I item = items.get(i);
			O processedItem = processItem(item, contribution);
			if (processedItem != null) {
				processedChunk.add(processedItem);
				// keep track of the input item each output item was produced from, so
				// that it can be re-processed during a chunk scan
				scanItems.add(new ScanItem<>(item, processedItem, readPositions.get(i)));
			}
		}
		return processedChunk;
	}

	/*
	 * Re-process the items of a retried chunk write, as during a scan.
	 */
	private Chunk<O> reprocessChunk(List<ScanItem<I, O>> items, StepContribution contribution,
			List<ScanItem<I, O>> scanItems) throws Exception {
		Chunk<O> processedChunk = new Chunk<>();
		for (ScanItem<I, O> item : items) {
			O processedItem = this.processorTransactional ? processItem(item.input(), contribution) : item.output();
			if (processedItem != null) {
				processedChunk.add(processedItem);
				scanItems.add(new ScanItem<>(item.input(), processedItem, item.readPosition()));
			}
		}
		return processedChunk;
	}

	private @Nullable O processItem(I item, StepContribution contribution) throws Exception {
		ItemProcessEvent itemProcessEvent = new ItemProcessEvent(contribution.getStepExecution().getStepName(),
				contribution.getStepExecution().getId());
		String fullyQualifiedMetricName = METRICS_PREFIX + "item.process";
		Observation observation = Observation.createNotStarted(fullyQualifiedMetricName, this.observationRegistry)
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".job.name",
					contribution.getStepExecution().getJobExecution().getJobInstance().getJobName())
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".step.name",
					contribution.getStepExecution().getStepName())
			.start();
		itemProcessEvent.begin();
		O processedItem = null;
		try (var scope = observation.openScope()) {
			this.compositeItemProcessListener.beforeProcess(item);
			processedItem = doProcess(item);
			if (processedItem == null) {
				contribution.incrementFilterCount();
			}
			this.compositeItemProcessListener.afterProcess(item, processedItem);
			itemProcessEvent.itemProcessStatus = BatchMetrics.STATUS_SUCCESS;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_SUCCESS);
		}
		catch (Exception exception) {
			this.compositeItemProcessListener.onProcessError(item, exception);
			if (this.faultTolerant && exception instanceof RetryException retryException) {
				doSkipInProcess(item, retryException, contribution);
			}
			else {
				throw exception;
			}
			itemProcessEvent.itemProcessStatus = BatchMetrics.STATUS_FAILURE;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_FAILURE);
			observation.error(exception);
		}
		finally {
			itemProcessEvent.commit();
			observation.stop();
		}
		return processedItem;
	}

	private @Nullable O doProcess(I item) throws Exception {
		if (this.faultTolerant) {
			Retryable<@Nullable O> retryableProcess = new Retryable<@Nullable O>() {
				@Override
				public @Nullable O execute() throws Throwable {
					StepContext context = StepSynchronizationManager.getContext();
					final StepExecution stepExecution = context == null ? null : context.getStepExecution();
					if (isConcurrent() && stepExecution != null) {
						StepSynchronizationManager.register(stepExecution);
					}
					try {
						return itemProcessor.process(item);
					}
					finally {
						if (isConcurrent() && stepExecution != null) {
							StepSynchronizationManager.close();
						}
					}
				}

				@Override
				public String getName() {
					return "Retryable process operation";
				}
			};
			return this.retryTemplate.execute(retryableProcess);
		}
		else {
			return this.itemProcessor.process(item);
		}
	}

	private void doSkipInProcess(I item, RetryException retryException, StepContribution contribution) {
		Throwable cause = retryException.getCause();
		if (this.skipPolicy.shouldSkip(cause, contribution.getStepSkipCount())) {
			this.compositeSkipListener.onSkipInProcess(item, retryException.getCause());
			contribution.incrementProcessSkipCount();
		}
		else {
			throw new NonSkippableProcessException("Skip policy rejected skipping item", cause);
		}
	}

	private void writeChunk(Chunk<O> chunk, List<ScanItem<I, O>> scanItems, StepContribution contribution,
			TransactionStatus status) throws Exception {
		ChunkWriteEvent chunkWriteEvent = new ChunkWriteEvent(contribution.getStepExecution().getStepName(),
				contribution.getStepExecution().getId(), chunk.size());
		String fullyQualifiedMetricName = METRICS_PREFIX + "chunk.write";
		Observation observation = Observation.createNotStarted(fullyQualifiedMetricName, this.observationRegistry)
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".job.name",
					contribution.getStepExecution().getJobExecution().getJobInstance().getJobName())
			.lowCardinalityKeyValue(fullyQualifiedMetricName + ".step.name",
					contribution.getStepExecution().getStepName())
			.start();
		chunkWriteEvent.begin();
		boolean writing = false;
		try (var scope = observation.openScope()) {
			this.compositeItemWriteListener.beforeWrite(chunk);
			writing = true;
			try {
				doWrite(chunk);
			}
			catch (Error error) {
				if (!this.faultTolerant) {
					throw error;
				}
				throw new WriteError(error);
			}
			writing = false;
			// the write may return normally (eg because the writer swallowed an
			// exception) even though a participant (eg a JPA transaction manager,
			// after a resource-level failure like an OptimisticLockException) has
			// independently marked the transaction rollback-only: the chunk must not be
			// counted as written in that case
			if (status.isRollbackOnly()) {
				throw new SilentlyRolledBackException(
						"The chunk write completed without an exception, but the transaction is rollback-only");
			}
			contribution.incrementWriteCount(chunk.size());
			this.compositeItemWriteListener.afterWrite(chunk);
			chunkWriteEvent.chunkWriteStatus = BatchMetrics.STATUS_SUCCESS;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_SUCCESS);
		}
		catch (Exception exception) {
			this.compositeItemWriteListener.onWriteError(exception, chunk);
			chunkWriteEvent.chunkWriteStatus = BatchMetrics.STATUS_FAILURE;
			observation.lowCardinalityKeyValue(fullyQualifiedMetricName + ".status", BatchMetrics.STATUS_FAILURE);
			observation.error(exception);

			if (exception instanceof SilentlyRolledBackException) {
				logger.error("Chunk write completed but the transaction was independently marked rollback-only",
						exception);
			}
			else if (this.faultTolerant && writing) {
				// Without synchronization the filter contribution is already retained on
				// rollback.
				long pendingFilterCount = TransactionSynchronizationManager.isSynchronizationActive()
						? contribution.getFilterCount() : 0;
				Throwable writeFailure = (exception instanceof WriteError) ? exception.getCause() : exception;
				this.chunkTracker.get()
					.writeFailed(Objects.requireNonNull(writeFailure), scanItems, pendingFilterCount);
			}
			else {
				logger.error("Chunk write failed with an exception that cannot be skipped");
			}
			throw exception;
		}
		finally {
			chunkWriteEvent.commit();
			observation.stop();
		}
	}

	private void doWrite(Chunk<O> chunk) throws Exception {
		// retried in a new transaction by processNextChunkWithRetry()
		this.itemWriter.write(chunk);
	}

	/*
	 * Re-attempt a single item in its own transaction after the enclosing chunk has been
	 * rolled back. Unless the item processor has been marked as non-transactional, the
	 * item is re-processed first: the output produced in the rolled back transaction may
	 * have been mutated by the failed write (a JPA entity whose flush failed, for
	 * example) and would otherwise fail again for an unrelated reason.
	 *
	 * Returns the chunk that was actually written, which is empty if the re-processed
	 * item was filtered out or skipped in processing.
	 */
	private Chunk<O> scan(ScanItem<I, O> scanItem, StepContribution contribution, TransactionStatus status)
			throws Exception {
		O item = this.processorTransactional ? processItem(scanItem.input(), contribution) : scanItem.output();
		if (item == null) {
			// the item was filtered out or skipped while being re-processed: there is
			// nothing left to write
			return new Chunk<>();
		}
		Chunk<O> singleItemChunk = new Chunk<>(item);
		// listeners are not designed to throw: an exception thrown by one of them is
		// not a write failure of the item, so it is kept out of the try block below and
		// is never checked against the skip policy. It fails the step, as it does when
		// the chunk is written in writeChunk().
		try {
			this.compositeItemWriteListener.beforeWrite(singleItemChunk);
		}
		catch (Exception listenerException) {
			notifyChunkError(listenerException, singleItemChunk);
			throw listenerException;
		}
		try {
			this.itemWriter.write(singleItemChunk);
			// see the equivalent check in writeChunk(): the write may return normally
			// even though the transaction has independently been marked rollback-only
			if (status.isRollbackOnly()) {
				throw new SilentlyRolledBackException(
						"The scanned item write completed without an exception, but the transaction is rollback-only");
			}
			contribution.incrementWriteCount(singleItemChunk.size());
		}
		catch (Exception exception) {
			// the chunk listener is notified from here rather than from the caller's
			// error handling, because this is where the item that failed is known:
			// the skip path below does not propagate the exception at all, and by the
			// time the other path does, the caller no longer has a processed chunk to
			// report
			if (this.skipPolicy.shouldSkip(exception, contribution.getStepSkipCount())) {
				this.compositeSkipListener.onSkipInWrite(item, exception);
				contribution.incrementWriteSkipCount();
				contribution.getStepExecution().incrementRollbackCount();
				status.setRollbackOnly();
				this.chunkTracker.get().scannedItemSkipped();
				notifyChunkError(exception, singleItemChunk);
				return singleItemChunk;
			}
			else {
				logger.error("Failed to write item: " + item, exception);
				this.compositeItemWriteListener.onWriteError(exception, singleItemChunk);
				notifyChunkError(exception, singleItemChunk);
				throw new NonSkippableWriteException("Skip policy rejected skipping item", exception);
			}
		}
		try {
			this.compositeItemWriteListener.afterWrite(singleItemChunk);
		}
		catch (Exception listenerException) {
			notifyChunkError(listenerException, singleItemChunk);
			throw listenerException;
		}
		return singleItemChunk;
	}

	private boolean isConcurrent() {
		return this.taskExecutor != null;
	}

	/*
	 * Retry only write failures, as the given policy does. A retried attempt that fails
	 * before or after the write is not retried.
	 */
	private class ChunkWriteRetryPolicy implements RetryPolicy {

		private final RetryPolicy delegate;

		ChunkWriteRetryPolicy(RetryPolicy delegate) {
			this.delegate = delegate;
		}

		@Override
		public boolean shouldRetry(Throwable throwable) {
			return chunkTracker.get().isWriteFailure(throwable) && this.delegate.shouldRetry(throwable);
		}

		@Override
		public Duration getTimeout() {
			return this.delegate.getTimeout();
		}

		@Override
		public BackOff getBackOff() {
			return this.delegate.getBackOff();
		}

	}

	/*
	 * Signals that a write returned normally while the transaction it ran in had already
	 * been independently marked rollback-only by a participant (eg a JPA transaction
	 * manager, after a resource-level failure like an OptimisticLockException that a
	 * retried write no longer raises). It is used internally to route this case into the
	 * same failure handling as a write that threw, so that the chunk is never counted as
	 * committed.
	 */
	/*
	 * Wraps an Error thrown by the writer, so that the chunk is rolled back like after
	 * any write failure. The Error itself is retried or skipped.
	 */
	private static class WriteError extends RuntimeException {

		WriteError(Error error) {
			super(error);
		}

	}

	private static class SilentlyRolledBackException extends RuntimeException {

		SilentlyRolledBackException(String message) {
			super(message);
		}

	}

	/**
	 * An input item together with the output item produced for it by the
	 * {@link ItemProcessor}, retained so that the item can be re-attempted during a chunk
	 * scan.
	 *
	 * @param input the item as read by the item reader
	 * @param output the item as produced by the item processor
	 * @param readPosition the number of reads, since the reader checkpoint saved in the
	 * execution context, that returned an item or were skipped, up to and including the
	 * one that returned the input item
	 */
	private record ScanItem<I, O>(I input, O output, int readPosition) {
	}

	/**
	 * The state of a step execution that is saved in a chunk transaction, retained so
	 * that it can be restored if that transaction is not committed. The read and skip
	 * counts are not part of it: the items have been read, and the skipped items have
	 * been reported to the skip listener, whatever the outcome of the transaction.
	 *
	 * @param version the version of the step execution
	 * @param writeCount the number of items written
	 * @param filterCount the number of items filtered out
	 * @param commitCount the number of commits
	 * @param rollbackCount the number of rollbacks
	 * @param executionContext a copy of the execution context of the step execution
	 */
	private record StepExecutionState(@Nullable Integer version, long writeCount, long filterCount, long commitCount,
			long rollbackCount, ExecutionContext executionContext) {

		static StepExecutionState of(StepExecution stepExecution) {
			return new StepExecutionState(stepExecution.getVersion(), stepExecution.getWriteCount(),
					stepExecution.getFilterCount(), stepExecution.getCommitCount(), stepExecution.getRollbackCount(),
					new ExecutionContext(stepExecution.getExecutionContext()));
		}

		void restore(StepExecution stepExecution) {
			if (this.version != null) {
				stepExecution.setVersion(this.version);
			}
			stepExecution.setWriteCount(this.writeCount);
			stepExecution.setFilterCount(this.filterCount);
			stepExecution.setCommitCount(this.commitCount);
			// The synchronization counts this rollback once, even if processing already
			// did.
			stepExecution.setRollbackCount(this.rollbackCount);
			// Preserve references injected into step-scoped components while scanning
			// continues.
			ExecutionContext context = stepExecution.getExecutionContext();
			for (var entry : context.entrySet()) {
				if (!this.executionContext.containsKey(entry.getKey())) {
					context.remove(entry.getKey());
				}
			}
			this.executionContext.entrySet().forEach(entry -> context.put(entry.getKey(), entry.getValue()));
		}

	}

	private static class ChunkTracker<I, O> {

		static <T, U> ChunkTracker<T, U> create() {
			return new ChunkTracker<>();
		}

		private boolean moreItems;

		private boolean scanMode;

		@Nullable private LinkedList<ScanItem<I, O>> pendingScanItems;

		private int readsSinceCheckpoint;

		private int lastScannedReadPosition;

		private boolean scannedItemSkipped;

		private long pendingFilterCount;

		@Nullable private List<ScanItem<I, O>> writeRetryItems;

		@Nullable private Throwable writeFailure;

		@Nullable private Throwable lastWriteFailure;

		void init() {
			this.moreItems = true;
			this.scanMode = false;
			this.pendingScanItems = null;
			this.readsSinceCheckpoint = 0;
			this.lastScannedReadPosition = 0;
			this.scannedItemSkipped = false;
			this.pendingFilterCount = 0;
			this.writeRetryItems = null;
			this.writeFailure = null;
			this.lastWriteFailure = null;
		}

		/*
		 * Keep the items of the last failed attempt for the next one and the scan, and
		 * the items filtered out by all attempts.
		 */
		void writeFailed(Throwable exception, List<ScanItem<I, O>> scanItems, long filterCount) {
			this.writeFailure = exception;
			this.pendingFilterCount = (this.writeRetryItems == null) ? filterCount
					: this.pendingFilterCount + filterCount;
			this.writeRetryItems = List.copyOf(scanItems);
		}

		boolean hasWriteFailure() {
			return this.writeFailure != null;
		}

		@Nullable Throwable consumeWriteFailure() {
			Throwable exception = this.writeFailure;
			if (exception != null) {
				this.lastWriteFailure = exception;
			}
			this.writeFailure = null;
			return exception;
		}

		boolean isWriteFailure(@Nullable Throwable throwable) {
			return throwable != null && throwable == this.lastWriteFailure;
		}

		/*
		 * The items of the chunk write being retried, if any.
		 */
		@Nullable List<ScanItem<I, O>> getWriteRetryItems() {
			return this.writeRetryItems;
		}

		void writeRetryCompleted() {
			this.writeRetryItems = null;
			this.writeFailure = null;
			this.lastWriteFailure = null;
		}

		/*
		 * The reader state has just been persisted: reads are now counted from there.
		 */
		void readerCheckpointSaved() {
			this.readsSinceCheckpoint = 0;
		}

		void recordRead() {
			this.readsSinceCheckpoint++;
		}

		int getReadsSinceCheckpoint() {
			return this.readsSinceCheckpoint;
		}

		int getLastScannedReadPosition() {
			return this.lastScannedReadPosition;
		}

		void reset() {
			this.moreItems = false;
		}

		boolean moreItems() {
			return this.moreItems || this.scanMode;
		}

		void enterScanMode(List<ScanItem<I, O>> scanItems, long filterCount) {
			this.scanMode = true;
			this.pendingScanItems = new LinkedList<>(scanItems);
			this.pendingFilterCount = filterCount;
		}

		long getPendingFilterCount() {
			return this.pendingFilterCount;
		}

		void filtersCommitted() {
			this.pendingFilterCount = 0;
		}

		boolean isScanMode() {
			return this.scanMode;
		}

		@Nullable ScanItem<I, O> pollNextScanItem() {
			ScanItem<I, O> scanItem = (this.pendingScanItems != null) ? this.pendingScanItems.poll() : null;
			if (scanItem != null) {
				this.lastScannedReadPosition = scanItem.readPosition();
			}
			return scanItem;
		}

		/*
		 * The item that has just been polled has been skipped on write, in a transaction
		 * that is rolled back.
		 */
		void scannedItemSkipped() {
			this.scannedItemSkipped = true;
		}

		/*
		 * Tell whether a scanned item has been skipped on write since the last call.
		 */
		boolean consumeScannedItemSkip() {
			boolean skipped = this.scannedItemSkipped;
			this.scannedItemSkipped = false;
			return skipped;
		}

		boolean hasPendingScanItems() {
			return this.pendingScanItems != null && !this.pendingScanItems.isEmpty();
		}

		void exitScanMode() {
			this.scanMode = false;
			this.pendingScanItems = null;
		}

	}

}
