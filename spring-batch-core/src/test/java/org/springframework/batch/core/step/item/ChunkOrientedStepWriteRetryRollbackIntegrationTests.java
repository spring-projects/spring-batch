/*
 * Copyright 2026-present the original author or authors.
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
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.listener.ItemWriteListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.support.DatabaseType;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.retry.RetryListener;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.Retryable;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.support.JdbcTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Tests that failed write attempts of a fault-tolerant {@link ChunkOrientedStep} are
 * rolled back.
 *
 * @author Kim ByeongChang
 */
class ChunkOrientedStepWriteRetryRollbackIntegrationTests {

	@Test
	void failedWriteAttemptsAreNotCommittedInSequentialStep() throws Exception {
		assertOnlySuccessfulAttemptIsCommitted(false);
	}

	@Test
	void failedWriteAttemptsAreNotCommittedInConcurrentStep() throws Exception {
		assertOnlySuccessfulAttemptIsCommitted(true);
	}

	private void assertOnlySuccessfulAttemptIsCommitted(boolean concurrent) throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context)
				.writer(insertingWriter(jdbcTemplate, attempts, 2));
			if (concurrent) {
				stepBuilder.taskExecutor(new SimpleAsyncTaskExecutor());
			}

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(3, attempts.get());
			assertEquals(5, stepExecution.getReadCount());
			assertEquals(5, stepExecution.getWriteCount());
			assertEquals(1, stepExecution.getCommitCount());
			assertEquals(2, stepExecution.getRollbackCount());
			assertEquals(List.of(1, 2, 3, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void retriedWriteReprocessesItemsThatWereNotFilteredOut() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			List<Integer> processed = new CopyOnWriteArrayList<>();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).processor(item -> {
				processed.add(item);
				return item == 3 ? null : item;
			}).writer(insertingWriter(jdbcTemplate, attempts, 2));

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			// each retry re-processes the items that were not filtered out
			assertEquals(List.of(1, 2, 3, 4, 5, 1, 2, 4, 5, 1, 2, 4, 5), processed);
			assertEquals(5, stepExecution.getReadCount());
			assertEquals(1, stepExecution.getFilterCount());
			assertEquals(4, stepExecution.getWriteCount());
			assertEquals(List.of(1, 2, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void retriedWriteDoesNotReprocessItemsWithNonTransactionalProcessor() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			List<Integer> processed = new CopyOnWriteArrayList<>();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).processor(item -> {
				processed.add(item);
				return item == 3 ? null : item;
			}).processorNonTransactional().writer(insertingWriter(jdbcTemplate, attempts, 2));

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(List.of(1, 2, 3, 4, 5), processed);
			assertEquals(1, stepExecution.getFilterCount());
			assertEquals(4, stepExecution.getWriteCount());
			assertEquals(List.of(1, 2, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void exhaustedWriteRetryScansChunkWithoutCommittingFailedAttempts() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			ItemWriter<Integer> writer = chunk -> {
				for (Integer item : chunk) {
					jdbcTemplate.update("insert into target (item) values (?)", item);
				}
				if (chunk.getItems().contains(3)) {
					throw new TransientDataAccessResourceException("failure on item 3");
				}
			};
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).writer(writer)
				.skip(TransientDataAccessResourceException.class)
				.skipLimit(1);

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(4, stepExecution.getWriteCount());
			assertEquals(1, stepExecution.getWriteSkipCount());
			assertEquals(List.of(1, 2, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void exhaustedWriteRetryWithNonSkippableExceptionFailsStepWithoutCommittingFailedAttempts() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context)
				.writer(insertingWriter(jdbcTemplate, attempts, Integer.MAX_VALUE));

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
			assertEquals(3, attempts.get());
			assertEquals(0, stepExecution.getWriteCount());
			assertEquals(0, stepExecution.getCommitCount());
			assertEquals(3, stepExecution.getRollbackCount());
			assertEquals(List.of(), targetRows(jdbcTemplate));
		}
	}

	@Test
	void writeListenerFailureIsNotRetried() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context)
				.writer(insertingWriter(jdbcTemplate, attempts, 0))
				.listener(new ItemWriteListener<Integer>() {
					@Override
					public void afterWrite(Chunk<? extends Integer> items) {
						throw new TransientDataAccessResourceException("listener failure");
					}
				});

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
			assertEquals(1, attempts.get());
			assertEquals(List.of(), targetRows(jdbcTemplate));
		}
	}

	@Test
	void retriedAttemptFailingInProcessingFailsStepWithoutRetrySuccess() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			AtomicInteger processed = new AtomicInteger();
			List<String> retrySuccesses = new CopyOnWriteArrayList<>();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).processor(item -> {
				// fails when the items are re-processed for the first retry
				if (processed.incrementAndGet() > 5) {
					throw new IllegalStateException("processing failure");
				}
				return item;
			}).writer(insertingWriter(jdbcTemplate, attempts, 1)).retryListener(new RetryListener() {
				@Override
				public void onRetrySuccess(RetryPolicy retryPolicy, Retryable<?> retryable, Object result) {
					retrySuccesses.add(retryable.getName());
				}
			});

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
			assertEquals(1, attempts.get());
			assertEquals(List.of(), retrySuccesses);
			assertEquals(List.of(), targetRows(jdbcTemplate));
		}
	}

	@Test
	void itemSkippedInProcessingDuringRetryIsNotProcessedAgain() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			List<Integer> processed = new CopyOnWriteArrayList<>();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).processor(item -> {
				processed.add(item);
				// item 3 is skipped when it is re-processed for the first retry
				if (item == 3 && processed.size() > 5) {
					throw new IllegalStateException("processing failure");
				}
				return item;
			}).writer(insertingWriter(jdbcTemplate, attempts, 2)).skip(IllegalStateException.class).skipLimit(1);

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(List.of(1, 2, 3, 4, 5, 1, 2, 3, 4, 5, 1, 2, 4, 5), processed);
			assertEquals(1, stepExecution.getProcessSkipCount());
			assertEquals(4, stepExecution.getWriteCount());
			assertEquals(List.of(1, 2, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void retryTimeoutIncludesFirstAttempt() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ItemWriter<Integer> slowFailingWriter = chunk -> {
				attempts.incrementAndGet();
				Thread.sleep(300);
				throw new TransientDataAccessResourceException("transient failure");
			};
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).writer(slowFailingWriter)
				.retryPolicy(RetryPolicy.builder()
					.maxRetries(2)
					.delay(Duration.ZERO)
					.timeout(Duration.ofMillis(100))
					.includes(TransientDataAccessResourceException.class)
					.build());

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
			assertEquals(1, attempts.get());
			assertEquals(List.of(), targetRows(jdbcTemplate));
		}
	}

	@Test
	void errorThrownByWriterIsRetried() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ItemWriter<Integer> writer = chunk -> {
				for (Integer item : chunk) {
					jdbcTemplate.update("insert into target (item) values (?)", item);
				}
				if (attempts.incrementAndGet() == 1) {
					throw new AssertionError("error on first attempt");
				}
			};
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).writer(writer)
				.retryPolicy(RetryPolicy.builder()
					.maxRetries(2)
					.delay(Duration.ZERO)
					.includes(AssertionError.class)
					.build());

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(2, attempts.get());
			assertEquals(List.of(1, 2, 3, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void interruptedExceptionThrownByWriterIsRetriedInConcurrentStep() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);
			AtomicInteger attempts = new AtomicInteger();
			ItemWriter<Integer> writer = chunk -> {
				if (attempts.incrementAndGet() == 1) {
					throw new InterruptedException("interrupted on first attempt");
				}
				for (Integer item : chunk) {
					jdbcTemplate.update("insert into target (item) values (?)", item);
				}
			};
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = stepBuilder(context).writer(writer)
				.taskExecutor(new SimpleAsyncTaskExecutor())
				.retryPolicy(RetryPolicy.builder()
					.maxRetries(2)
					.delay(Duration.ZERO)
					.includes(InterruptedException.class)
					.build());

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
			assertEquals(2, attempts.get());
			assertEquals(List.of(1, 2, 3, 4, 5), targetRows(jdbcTemplate));
		}
	}

	@Test
	void errorThrownByWriterIsNotWrappedInNonFaultTolerantStep() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				JobConfiguration.class)) {
			List<Exception> writeErrors = new CopyOnWriteArrayList<>();
			ChunkOrientedStepBuilder<Integer, Integer> stepBuilder = new ChunkOrientedStepBuilder<Integer, Integer>(
					context.getBean(JobRepository.class), 5)
				.reader(new ListItemReader<>(List.of(1, 2, 3, 4, 5)))
				.writer(chunk -> {
					throw new AssertionError("error");
				})
				.transactionManager(context.getBean(JdbcTransactionManager.class))
				.listener(new ItemWriteListener<Integer>() {
					@Override
					public void onWriteError(Exception exception, Chunk<? extends Integer> items) {
						writeErrors.add(exception);
					}
				});

			StepExecution stepExecution = run(context, stepBuilder);

			assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
			assertInstanceOf(AssertionError.class, stepExecution.getFailureExceptions().get(0));
			assertEquals(List.of(), writeErrors);
		}
	}

	/*
	 * Inserts the items, then fails on the first {@code failures} calls.
	 */
	private static ItemWriter<Integer> insertingWriter(JdbcTemplate jdbcTemplate, AtomicInteger attempts,
			int failures) {
		return chunk -> {
			for (Integer item : chunk) {
				jdbcTemplate.update("insert into target (item) values (?)", item);
			}
			if (attempts.incrementAndGet() <= failures) {
				throw new TransientDataAccessResourceException("transient failure, attempt " + attempts.get());
			}
		};
	}

	private static ChunkOrientedStepBuilder<Integer, Integer> stepBuilder(ApplicationContext context) {
		return new ChunkOrientedStepBuilder<Integer, Integer>(context.getBean(JobRepository.class), 5)
			.reader(new ListItemReader<>(List.of(1, 2, 3, 4, 5)))
			.transactionManager(context.getBean(JdbcTransactionManager.class))
			.faultTolerant()
			.retryPolicy(RetryPolicy.builder()
				.maxRetries(2)
				.delay(Duration.ZERO)
				.includes(TransientDataAccessResourceException.class)
				.build());
	}

	private static StepExecution run(ApplicationContext context, ChunkOrientedStepBuilder<Integer, Integer> stepBuilder)
			throws Exception {
		JobRepository jobRepository = context.getBean(JobRepository.class);
		JobExecution jobExecution = context.getBean(JobOperator.class)
			.start(new JobBuilder("job", jobRepository).start(stepBuilder.build()).build(), new JobParameters());
		return jobExecution.getStepExecutions().iterator().next();
	}

	private static List<Integer> targetRows(JdbcTemplate jdbcTemplate) {
		return jdbcTemplate.queryForList("select item from target order by item", Integer.class);
	}

	@Configuration
	@EnableBatchProcessing
	@EnableJdbcJobRepository
	static class JobConfiguration {

		@Bean
		public DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
				.addScript(DatabaseType.H2.getProductSchemaDrop())
				.addScript(DatabaseType.H2.getProductSchema())
				.generateUniqueName(true)
				.build();
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

		@Bean
		public JdbcTemplate jdbcTemplate(DataSource dataSource) {
			JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
			jdbcTemplate.execute("create table target (item int)");
			return jdbcTemplate;
		}

	}

}
