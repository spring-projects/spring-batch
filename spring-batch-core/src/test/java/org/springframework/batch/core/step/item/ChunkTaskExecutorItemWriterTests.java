/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.item;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ChunkTaskExecutorItemWriterTests {

	@Test
	void stepContextIsPropagatedToWorkerThread() throws Exception {
		// given
		StepExecution stepExecution = createStepExecution();
		AtomicReference<StepContext> capturedContext = new AtomicReference<>();
		ChunkProcessor<String> chunkProcessor = (chunk, contribution) -> {
			capturedContext.set(StepSynchronizationManager.getContext());
			contribution.setExitStatus(ExitStatus.COMPLETED);
		};
		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(1);
		taskExecutor.setThreadNamePrefix("worker-thread-");
		taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
		taskExecutor.afterPropertiesSet();
		try {
			ChunkTaskExecutorItemWriter<String> itemWriter = new ChunkTaskExecutorItemWriter<>(chunkProcessor,
					taskExecutor);
			itemWriter.beforeStep(stepExecution);

			// when
			itemWriter.write(Chunk.of("foo", "bar"));
			ExitStatus exitStatus = itemWriter.afterStep(stepExecution);

			// then
			assertEquals(ExitStatus.COMPLETED.getExitCode(), exitStatus.getExitCode());
			StepContext context = capturedContext.get();
			assertNotNull(context, "StepContext should be available on the worker thread");
			assertEquals(stepExecution, context.getStepExecution());
		}
		finally {
			taskExecutor.shutdown();
		}
	}

	@Test
	void stateIsResetBeforeEachStep() {
		// given
		ChunkProcessor<String> chunkProcessor = (chunk, contribution) -> {
			contribution.incrementWriteCount(chunk.size());
			contribution.setExitStatus(ExitStatus.COMPLETED);
		};
		ChunkTaskExecutorItemWriter<String> itemWriter = new ChunkTaskExecutorItemWriter<>(chunkProcessor,
				new SyncTaskExecutor());
		StepExecution firstStepExecution = createStepExecution();
		itemWriter.beforeStep(firstStepExecution);
		itemWriter.write(Chunk.of("foo", "bar"));
		itemWriter.afterStep(firstStepExecution);
		assertEquals(2, firstStepExecution.getWriteCount());
		assertEquals(1, firstStepExecution.getCommitCount());

		// when
		StepExecution secondStepExecution = createStepExecution();
		itemWriter.beforeStep(secondStepExecution);
		ExitStatus exitStatus = itemWriter.afterStep(secondStepExecution);

		// then
		assertEquals(ExitStatus.COMPLETED.getExitCode(), exitStatus.getExitCode());
		assertEquals("Waited for 0 results.", exitStatus.getExitDescription());
		assertEquals(0, secondStepExecution.getWriteCount());
		assertEquals(0, secondStepExecution.getCommitCount());
	}

	@Test
	void stepEndTimeIncludesWorkersProcessingTime() throws Exception {
		// given
		AtomicReference<LocalDateTime> workerEndTime = new AtomicReference<>();
		ChunkProcessor<String> chunkProcessor = (chunk, contribution) -> {
			Thread.sleep(500);
			contribution.incrementWriteCount(chunk.size());
			workerEndTime.set(LocalDateTime.now());
		};
		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(1);
		taskExecutor.setThreadNamePrefix("worker-thread-");
		taskExecutor.afterPropertiesSet();
		try {
			ChunkOrientedStep<String, String> step = new ChunkOrientedStepBuilder<String, String>(
					new ResourcelessJobRepository(), 2)
				.reader(new ListItemReader<>(List.of("foo", "bar")))
				.writer(new ChunkTaskExecutorItemWriter<>(chunkProcessor, taskExecutor))
				.transactionManager(new ResourcelessTransactionManager())
				.build();
			StepExecution stepExecution = createStepExecution();

			// when
			step.execute(stepExecution);

			// then
			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(2, stepExecution.getWriteCount());
			LocalDateTime endTime = stepExecution.getEndTime();
			assertNotNull(endTime);
			assertNotNull(workerEndTime.get());
			assertFalse(endTime.isBefore(workerEndTime.get()),
					"The step end time should not be before the end of the processing of the chunks by workers");
		}
		finally {
			taskExecutor.shutdown();
		}
	}

	private StepExecution createStepExecution() {
		return new StepExecution("step", new JobExecution(1, new JobInstance(1, "job"), new JobParameters()));
	}

}
