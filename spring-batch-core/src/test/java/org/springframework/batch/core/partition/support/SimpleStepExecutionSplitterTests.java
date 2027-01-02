/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition.support;

import org.springframework.batch.infrastructure.support.DatabaseType;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchConstants;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.partition.PartitionNameProvider;
import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JdbcJobRepositoryFactoryBean;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.delegatesTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class SimpleStepExecutionSplitterTests {

	private TaskletStep step;

	private JobRepository jobRepository;

	private StepExecution stepExecution;

	@BeforeEach
	void setUp() throws Exception {
		step = new TaskletStep("step");
		EmbeddedDatabase embeddedDatabase = new EmbeddedDatabaseBuilder()
			.addScript(DatabaseType.HSQL.getProductSchemaDrop())
			.addScript(DatabaseType.HSQL.getProductSchema())
			.generateUniqueName(true)
			.build();
		JdbcJobRepositoryFactoryBean factory = new JdbcJobRepositoryFactoryBean();
		factory.setDataSource(embeddedDatabase);
		factory.setTransactionManager(new JdbcTransactionManager(embeddedDatabase));
		factory.afterPropertiesSet();
		jobRepository = factory.getObject();
		step.setJobRepository(jobRepository);
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("job", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());
		stepExecution = jobRepository.createStepExecution("step", jobExecution);
	}

	@Test
	void testSimpleStepExecutionProviderJobRepositoryStep() throws Exception {
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> execs = splitter.split(stepExecution, 2);
		assertEquals(2, execs.size());
	}

	/*
	 * Tests the results of BATCH-2490
	 */
	@Test
	void testAddressabilityOfSetResults() throws Exception {
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> execs = splitter.split(stepExecution, 2);
		assertEquals(2, execs.size());

		StepExecution execution = execs.iterator().next();
		execs.remove(execution);
		assertEquals(1, execs.size());
	}

	@Test
	void testSimpleStepExecutionProviderJobRepositoryStepPartitioner() throws Exception {
		final Map<String, ExecutionContext> map = Collections.singletonMap("foo", new ExecutionContext());
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				gridSize -> map);
		assertEquals(1, splitter.split(stepExecution, 2).size());
	}

	@Test
	void testPersistStepExecutionContext() throws Exception {
		final Map<String, ExecutionContext> map = Map.of("foo", new ExecutionContext(Map.of("foo", "bar")), "bar",
				new ExecutionContext(Map.of("foo", "bar")));
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				gridSize -> map);
		Set<StepExecution> execs = splitter.split(stepExecution, 2);
		assertEquals(2, execs.size());

		for (StepExecution execution : execs) {
			StepExecution persisted = jobRepository.getStepExecution(execution.getId());
			assertNotNull(persisted);
			assertTrue(persisted.getExecutionContext().containsKey("foo"));
		}
	}

	@Test
	void testRestartedPartitionStartsWithContextOfPreviousExecution() throws Exception {
		// given a failed partition from a previous job execution
		Map<String, ExecutionContext> firstPartitions = Map.of("partition", new ExecutionContext(Map.of("foo", "bar")));
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				gridSize -> firstPartitions);
		StepExecution failedPartition = splitter.split(stepExecution, 1).iterator().next();
		failedPartition.setStatus(BatchStatus.FAILED);
		jobRepository.update(failedPartition);

		// when the job is restarted with a partitioner returning a different context
		JobExecution restartedJobExecution = jobRepository.createJobExecution(
				stepExecution.getJobExecution().getJobInstance(), new JobParameters(), new ExecutionContext());
		StepExecution restartedStepExecution = jobRepository.createStepExecution("step", restartedJobExecution);
		Map<String, ExecutionContext> otherPartitions = Map.of("partition", new ExecutionContext(Map.of("foo", "baz")));
		splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(), gridSize -> otherPartitions);
		Set<StepExecution> execs = splitter.split(restartedStepExecution, 1);

		// then the new partition is persisted with the context of the failed one
		assertEquals(1, execs.size());
		StepExecution restartedPartition = execs.iterator().next();
		StepExecution persisted = jobRepository.getStepExecution(restartedPartition.getId());
		assertNotNull(persisted);
		assertEquals("bar", persisted.getExecutionContext().get("foo"));
	}

	@Test
	void testRememberGridSize() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());
		stepExecution = update(split, stepExecution, BatchStatus.FAILED);
		assertEquals(2, provider.split(stepExecution, 3).size());
	}

	@Test
	void testRememberPartitionNames() throws Exception {
		class CustomPartitioner implements Partitioner, PartitionNameProvider {

			@Override
			public Map<String, ExecutionContext> partition(int gridSize) {
				return Collections.singletonMap("foo", new ExecutionContext());
			}

			@Override
			public Collection<String> getPartitionNames(int gridSize) {
				return Arrays.asList("foo");
			}

		}
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new CustomPartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(1, split.size());
		assertEquals("step:foo", split.iterator().next().getStepName());
		stepExecution = update(split, stepExecution, BatchStatus.FAILED);
		split = provider.split(stepExecution, 2);
		assertEquals("step:foo", split.iterator().next().getStepName());
	}

	@Test
	void testGetStepName() {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		assertEquals("step", provider.getStepName());
	}

	@Test
	void testUnknownStatus() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());
		stepExecution = update(split, stepExecution, BatchStatus.UNKNOWN);
		try {
			provider.split(stepExecution, 2);
		}
		catch (JobExecutionException e) {
			String message = e.getMessage();
			assertTrue(message.contains("UNKNOWN"), "Wrong message: " + message);
		}
	}

	@Test
	void testIncompleteStatus() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());
		stepExecution = update(split, stepExecution, BatchStatus.STARTED);
		// If not already complete we don't execute again
		try {
			provider.split(stepExecution, 2);
		}
		catch (JobExecutionException e) {
			String message = e.getMessage();
			assertTrue(message.contains("STARTED"), "Wrong message: " + message);
		}
	}

	@Test
	void testAbandonedStatus() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());
		stepExecution = update(split, stepExecution, BatchStatus.ABANDONED);
		// If not already complete we don't execute again
		try {
			provider.split(stepExecution, 2);
		}
		catch (JobExecutionException e) {
			String message = e.getMessage();
			assertTrue(message.contains("ABANDONED"), "Wrong message: " + message);
		}
	}

	@Test
	void testCompletedPartitionsSkippedByDefault() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());

		stepExecution = update(split, stepExecution, BatchStatus.COMPLETED, false);

		Set<StepExecution> restartSplit = provider.split(stepExecution, 2);
		assertEquals(0, restartSplit.size());
	}

	@Test
	void testCompletedPartitionsRestartWithAllowStartIfComplete() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		provider.setAllowStartIfComplete(true);

		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());

		stepExecution = update(split, stepExecution, BatchStatus.COMPLETED, false);

		Set<StepExecution> restartSplit = provider.split(stepExecution, 2);
		assertEquals(2, restartSplit.size());
	}

	@Test
	void testCompletedPartitionsRestartInSameJobExecution() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());

		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());

		stepExecution = update(split, stepExecution, BatchStatus.COMPLETED, true);

		Set<StepExecution> restartSplit = provider.split(stepExecution, 2);
		assertEquals(2, restartSplit.size());
	}

	@Test
	void testMixedStatusPartitionsRestartWithAllowStartIfComplete() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		provider.setAllowStartIfComplete(true);

		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());

		StepExecution restartStepExecution = updateMixedStatus(split, stepExecution);

		Set<StepExecution> restartSplit = provider.split(restartStepExecution, 2);
		assertEquals(2, restartSplit.size());
	}

	@Test
	void testMixedStatusPartitionsRestartWithoutAllowStartIfComplete() throws Exception {
		SimpleStepExecutionSplitter provider = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				new SimplePartitioner());
		// allowStartIfComplete = false (default)

		Set<StepExecution> split = provider.split(stepExecution, 2);
		assertEquals(2, split.size());

		StepExecution restartStepExecution = updateMixedStatus(split, stepExecution);

		// Only FAILED partition should restart, COMPLETED should be skipped
		Set<StepExecution> restartSplit = provider.split(restartStepExecution, 2);
		assertEquals(1, restartSplit.size());
	}

	@Test
	void testRestartAfterFailedFirstPartitioningPartitionsAgain() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		partitioner.failure = new IllegalStateException("partitioning failed");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		assertThrows(IllegalStateException.class, () -> splitter.split(stepExecution, 2));
		stepExecution = update(Set.of(), stepExecution, BatchStatus.FAILED, false);
		partitioner.failure = null;

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(2, execs.size());
		for (StepExecution execution : execs) {
			StepExecution persisted = jobRepository.getStepExecution(execution.getId());
			assertNotNull(persisted);
			assertTrue(persisted.getExecutionContext().containsKey("data"));
		}
	}

	@Test
	void testRestartAfterFailedFirstPartitioningDoesNotAskForUnknownNames() throws Exception {
		class StoredNamePartitioner implements Partitioner, PartitionNameProvider {

			private boolean failing = true;

			private String storedName;

			@Override
			public Map<String, ExecutionContext> partition(int gridSize) {
				if (failing) {
					throw new IllegalStateException("partitioning failed");
				}
				storedName = "foo";
				return Map.of(storedName, new ExecutionContext(Map.of("data", storedName)));
			}

			@Override
			public Collection<String> getPartitionNames(int gridSize) {
				if (storedName == null) {
					throw new IllegalStateException("no stored partition name");
				}
				return List.of(storedName);
			}

		}
		StoredNamePartitioner partitioner = new StoredNamePartitioner();
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		assertThrows(IllegalStateException.class, () -> splitter.split(stepExecution, 2));
		stepExecution = update(Set.of(), stepExecution, BatchStatus.FAILED, false);
		partitioner.failing = false;

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(1, execs.size());
		assertEquals("foo", execs.iterator().next().getExecutionContext().get("data"));
	}

	@Test
	void testRestartWithIncompletePartitionRecordsFails() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		Set<StepExecution> split = splitter.split(stepExecution, 2);
		StepExecution lost = split.stream()
			.filter(execution -> execution.getStepName().equals("step:bar"))
			.findFirst()
			.orElseThrow();
		split.remove(lost);
		jobRepository.deleteStepExecution(lost);
		stepExecution = update(split, stepExecution, BatchStatus.FAILED, false);

		JobExecutionException exception = assertThrows(JobExecutionException.class,
				() -> splitter.split(stepExecution, 2));

		assertTrue(exception.getMessage().contains("step:bar"), "Wrong message: " + exception.getMessage());
		assertFalse(exception.getMessage().contains("step:foo"), "Wrong message: " + exception.getMessage());
		assertEquals(0,
				jobRepository.countStepExecutions(stepExecution.getJobExecution().getJobInstance(), "step:bar"));
		assertEquals(1,
				jobRepository.countStepExecutions(stepExecution.getJobExecution().getJobInstance(), "step:foo"));
		assertEquals(1, partitioner.partitionCalls);
	}

	@Test
	void testRestartWithAllPartitionRecordsDoesNotPartitionAgain() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		Set<StepExecution> split = splitter.split(stepExecution, 2);
		stepExecution = update(split, stepExecution, BatchStatus.FAILED, false);

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(2, execs.size());
		assertEquals(1, partitioner.partitionCalls);
		for (StepExecution execution : execs) {
			assertTrue(execution.getExecutionContext().containsKey("data"));
		}
	}

	@Test
	void testRestartFindsPartitionRecordsOfAllPreviousExecutions() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		StepExecution secondManagerExecution = updateMixedStatus(splitter.split(stepExecution, 2), stepExecution);
		Set<StepExecution> split = splitter.split(secondManagerExecution, 2);
		stepExecution = update(split, secondManagerExecution, BatchStatus.FAILED, false);

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(1, execs.size());
		assertEquals(1, partitioner.partitionCalls);
	}

	@Test
	void testRestartWithChangedContextAndIncompletePartitionRecordsFails() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		Set<StepExecution> split = splitter.split(stepExecution, 2);
		StepExecution lost = split.stream()
			.filter(execution -> execution.getStepName().equals("step:bar"))
			.findFirst()
			.orElseThrow();
		split.remove(lost);
		jobRepository.deleteStepExecution(lost);
		stepExecution = update(split, stepExecution, BatchStatus.FAILED, false);
		stepExecution.getExecutionContext().putString(BatchConstants.BATCH_VERSION, "changed");

		JobExecutionException exception = assertThrows(JobExecutionException.class,
				() -> splitter.split(stepExecution, 2));

		assertTrue(exception.getMessage().contains("step:bar"), "Wrong message: " + exception.getMessage());
		assertEquals(1, partitioner.partitionCalls);
	}

	@Test
	void testRestartWithChangedContextAndAllPartitionRecordsDoesNotPartitionAgain() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		Set<StepExecution> split = splitter.split(stepExecution, 2);
		stepExecution = update(split, stepExecution, BatchStatus.FAILED, false);
		stepExecution.getExecutionContext().putString(BatchConstants.BATCH_VERSION, "changed");

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(2, execs.size());
		assertEquals(1, partitioner.partitionCalls);
		assertEquals("changed",
				jobRepository.getStepExecution(stepExecution.getId())
					.getExecutionContext()
					.getString(BatchConstants.BATCH_VERSION));
	}

	@Test
	void testRestartWithChangedContextAndNoPartitionRecordsPartitionsAgain() throws Exception {
		NamedPartitioner partitioner = new NamedPartitioner("foo", "bar");
		partitioner.failure = new IllegalStateException("partitioning failed");
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(jobRepository, step.getName(),
				partitioner);
		assertThrows(IllegalStateException.class, () -> splitter.split(stepExecution, 2));
		stepExecution = update(Set.of(), stepExecution, BatchStatus.FAILED, false);
		stepExecution.getExecutionContext().putString(BatchConstants.BATCH_VERSION, "changed");
		partitioner.failure = null;

		Set<StepExecution> execs = splitter.split(stepExecution, 2);

		assertEquals(2, execs.size());
		assertEquals(2, partitioner.partitionCalls);
	}

	@Test
	void testFirstPartitioningDoesNotReadJobExecutions() throws Exception {
		JobRepository repository = mock(JobRepository.class, delegatesTo(jobRepository));
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(repository, step.getName(),
				new NamedPartitioner("foo", "bar"));

		splitter.split(stepExecution, 2);

		verify(repository, never()).getJobExecutions(any());
	}

	@Test
	void testRestartWithoutPartitionNameProviderDoesNotReadJobExecutions() throws Exception {
		JobRepository repository = mock(JobRepository.class, delegatesTo(jobRepository));
		SimpleStepExecutionSplitter splitter = new SimpleStepExecutionSplitter(repository, step.getName(),
				new SimplePartitioner());
		Set<StepExecution> split = splitter.split(stepExecution, 2);
		stepExecution = update(split, stepExecution, BatchStatus.FAILED, false);

		splitter.split(stepExecution, 2);

		verify(repository, never()).getJobExecutions(any());
	}

	private static class NamedPartitioner implements Partitioner, PartitionNameProvider {

		private final List<String> names;

		private RuntimeException failure;

		private int partitionCalls;

		NamedPartitioner(String... names) {
			this.names = List.of(names);
		}

		@Override
		public Map<String, ExecutionContext> partition(int gridSize) {
			partitionCalls++;
			if (failure != null) {
				throw failure;
			}
			return names.stream()
				.collect(Collectors.toMap(name -> name, name -> new ExecutionContext(Map.of("data", name))));
		}

		@Override
		public Collection<String> getPartitionNames(int gridSize) {
			return names;
		}

	}

	private StepExecution updateMixedStatus(Set<StepExecution> split, StepExecution stepExecution) throws Exception {
		boolean first = true;
		for (StepExecution child : split) {
			child.setEndTime(LocalDateTime.now());
			child.setStatus(first ? BatchStatus.COMPLETED : BatchStatus.FAILED);
			jobRepository.update(child);
			first = false;
		}

		stepExecution.setEndTime(LocalDateTime.now());
		stepExecution.setStatus(BatchStatus.FAILED);
		jobRepository.update(stepExecution);

		JobExecution jobExecution = stepExecution.getJobExecution();
		jobExecution.setStatus(BatchStatus.FAILED);
		jobExecution.setEndTime(LocalDateTime.now());
		jobRepository.update(jobExecution);

		JobInstance jobInstance = jobExecution.getJobInstance();
		JobExecution newJobExecution = jobRepository.createJobExecution(jobInstance, jobExecution.getJobParameters(),
				jobExecution.getExecutionContext());
		StepExecution newStepExecution = jobRepository.createStepExecution(stepExecution.getStepName(),
				newJobExecution);
		newStepExecution.setExecutionContext(stepExecution.getExecutionContext());
		jobRepository.updateExecutionContext(newStepExecution);

		return newStepExecution;
	}

	private StepExecution update(Set<StepExecution> split, StepExecution stepExecution, BatchStatus status)
			throws Exception {
		return update(split, stepExecution, status, true);
	}

	private StepExecution update(Set<StepExecution> split, StepExecution stepExecution, BatchStatus status,
			boolean sameJobExecution) throws Exception {

		ExecutionContext executionContext = stepExecution.getExecutionContext();

		for (StepExecution child : split) {
			child.setEndTime(LocalDateTime.now());
			child.setStatus(status);
			jobRepository.update(child);
		}

		stepExecution.setEndTime(LocalDateTime.now());
		stepExecution.setStatus(status);
		jobRepository.update(stepExecution);

		JobExecution jobExecution = stepExecution.getJobExecution();
		if (!sameJobExecution) {
			jobExecution.setStatus(BatchStatus.FAILED);
			jobExecution.setEndTime(LocalDateTime.now());
			jobRepository.update(jobExecution);
			JobInstance jobInstance = jobExecution.getJobInstance();
			jobExecution = jobRepository.createJobExecution(jobInstance, jobExecution.getJobParameters(),
					jobExecution.getExecutionContext());
		}

		stepExecution = jobRepository.createStepExecution(stepExecution.getStepName(), jobExecution);
		stepExecution.setExecutionContext(executionContext);
		jobRepository.updateExecutionContext(stepExecution);
		return stepExecution;

	}

}
