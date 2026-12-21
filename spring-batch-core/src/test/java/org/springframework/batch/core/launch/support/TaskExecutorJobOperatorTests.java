/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.springframework.batch.infrastructure.support.DatabaseType;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.configuration.support.MapJobRegistry;
import org.springframework.batch.core.converter.DefaultJobParametersConverter;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.launch.JobInstanceAlreadyExistsException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.batch.core.repository.support.JdbcJobRepositoryFactoryBean;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.StoppableTasklet;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * @author Dave Syer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 * @author Jinwoo Bae
 * @author Yejeong Ham
 * @author Gabriel Hall
 */
class TaskExecutorJobOperatorTests {

	private TaskExecutorJobOperator jobOperator;

	private Job job;

	private JobRepository jobRepository;

	private JobRegistry jobRegistry;

	@BeforeEach
	void setUp() throws Exception {
		EmbeddedDatabase database = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
			.addScript(DatabaseType.H2.getProductSchemaDrop())
			.addScript(DatabaseType.H2.getProductSchema())
			.build();
		JdbcTransactionManager transactionManager = new JdbcTransactionManager(database);

		JdbcJobRepositoryFactoryBean jobRepositoryFactoryBean = new JdbcJobRepositoryFactoryBean();
		jobRepositoryFactoryBean.setDataSource(database);
		jobRepositoryFactoryBean.setTransactionManager(transactionManager);
		jobRepositoryFactoryBean.afterPropertiesSet();
		jobRepository = jobRepositoryFactoryBean.getObject();

		job = new JobBuilder("job", jobRepository)
			.start(new StepBuilder("step", jobRepository).tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED)
				.build())
			.build();

		jobRegistry = new MapJobRegistry();
		jobRegistry.register(job);

		jobOperator = new TaskExecutorJobOperator();
		jobOperator.setJobRepository(jobRepository);
		jobOperator.setJobRegistry(jobRegistry);
		jobOperator.afterPropertiesSet();
	}

	@Test
	void testStart() throws JobInstanceAlreadyCompleteException, NoSuchJobException,
			JobExecutionAlreadyRunningException, InvalidJobParametersException, JobRestartException {
		JobExecution jobExecution = jobOperator.start(job, new JobParameters());

		Assertions.assertNotNull(jobExecution);
		Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
	}

	@Test
	void testStartByNameWithProperties() throws Exception {
		JobOperator operator = jobOperator;
		Properties parameters = new Properties();
		parameters.setProperty("input", "sample");
		Long executionId = operator.start(job.getName(), parameters);

		JobExecution execution = jobRepository.getJobExecution(executionId);
		Assertions.assertNotNull(execution);
		Assertions.assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		Assertions.assertEquals(new JobParametersBuilder().addString("input", "sample").toJobParameters(),
				execution.getJobParameters());
		Assertions.assertThrows(JobInstanceAlreadyExistsException.class,
				() -> operator.start(job.getName(), parameters));
		Assertions.assertThrows(NoSuchJobException.class, () -> operator.start("missing", parameters));
	}

	@Test
	void testStartByNameUsesCustomConverterWithIncrementer() throws Exception {
		Job incrementableJob = new JobBuilder("incrementableJob", jobRepository)
			.incrementer(parameters -> new JobParametersBuilder().addLong("run.id", 1L).toJobParameters())
			.start(new StepBuilder("step", jobRepository).tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED)
				.build())
			.build();
		jobRegistry.register(incrementableJob);
		jobOperator.setJobParametersConverter(new DefaultJobParametersConverter() {
			@Override
			public JobParameters getJobParameters(Properties properties) {
				return new JobParametersBuilder().addString("converted", properties.getProperty("input"))
					.toJobParameters();
			}
		});
		Properties parameters = new Properties();
		parameters.setProperty("input", "sample");

		Long executionId = jobOperator.start(incrementableJob.getName(), parameters);

		JobExecution execution = jobRepository.getJobExecution(executionId);
		Assertions.assertNotNull(execution);
		Assertions.assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		Assertions.assertEquals(new JobParametersBuilder().addString("converted", "sample").toJobParameters(),
				execution.getJobParameters());
	}

	@Test
	void testRestart() throws Exception {
		Tasklet tasklet = new Tasklet() {
			boolean executed = false;

			@Override
			public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
				if (!executed) {
					executed = true;
					throw new RuntimeException("Planned failure");
				}
				return RepeatStatus.FINISHED;
			}
		};
		job = new JobBuilder("job", jobRepository)
			.start(new StepBuilder("step", jobRepository).tasklet(tasklet).build())
			.build();

		JobParameters jobParameters = new JobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		Assertions.assertNotNull(jobExecution);
		Assertions.assertEquals(BatchStatus.FAILED, jobExecution.getStatus());

		jobExecution = jobOperator.restart(jobExecution);

		Assertions.assertNotNull(jobExecution);
		Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
	}

	@Test
	void testRestartFromUnknownStatusSurfacesRealReason() throws Exception {
		JobParameters jobParameters = new JobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		Assertions.assertNotNull(jobExecution);
		Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

		// Simulate an execution that ended in UNKNOWN status.
		jobExecution.setStatus(BatchStatus.UNKNOWN);
		jobExecution.setEndTime(LocalDateTime.now());
		jobRepository.update(jobExecution);

		JobRestartException exception = Assertions.assertThrows(JobRestartException.class,
				() -> jobOperator.restart(jobExecution));

		Assertions.assertTrue(exception.getMessage().contains("Cannot restart job from UNKNOWN status"),
				"Expected the UNKNOWN status reason to be surfaced but was: " + exception.getMessage());
	}

	@Test
	void testStartWhenLastExecutionIsRunning() {
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo").toJobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance(job.getName(), jobParameters);
		// a freshly created execution is in STARTING status, i.e. running
		jobRepository.createJobExecution(jobInstance, jobParameters, new ExecutionContext());

		Assertions.assertThrows(JobExecutionAlreadyRunningException.class, () -> jobOperator.start(job, jobParameters));
	}

	@Test
	void testStartWhenLastExecutionIsComplete() throws Exception {
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo").toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);
		Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

		Assertions.assertThrows(JobInstanceAlreadyCompleteException.class, () -> jobOperator.start(job, jobParameters));
	}

	@Test
	void testRestartAfterSeveralFailedExecutions() throws Exception {
		Tasklet tasklet = new Tasklet() {
			int attempts = 0;

			@Override
			public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
				if (++attempts < 4) {
					throw new RuntimeException("Planned failure " + attempts);
				}
				return RepeatStatus.FINISHED;
			}
		};
		job = new JobBuilder("job", jobRepository)
			.start(new StepBuilder("step", jobRepository).tasklet(tasklet).build())
			.build();
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo").toJobParameters();

		// starting the same instance again is a restart
		JobExecution jobExecution = jobOperator.start(job, jobParameters);
		for (int i = 0; i < 3; i++) {
			Assertions.assertEquals(BatchStatus.FAILED, jobExecution.getStatus());
			jobExecution = jobOperator.start(job, jobParameters);
		}

		Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
		Assertions.assertEquals(4, jobRepository.getJobExecutions(jobExecution.getJobInstance()).size());
	}

	@Test
	void testStopDoesNotCloseTheScopeOfTheRunningStep() throws Exception {
		JobInstance jobInstance = jobRepository.createJobInstance(job.getName(), new JobParameters());
		// freshly created executions are in STARTING status, i.e. running
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, new JobParameters(),
				new ExecutionContext());
		StepExecution stepExecution = jobRepository.createStepExecution("step", jobExecution);
		var destroyed = new AtomicBoolean();
		// register the step execution as the thread running the step does
		StepContext stepContext = StepSynchronizationManager.register(stepExecution);
		try {
			stepContext.registerDestructionCallback("reader", () -> destroyed.set(true));

			jobOperator.stop(jobRepository.getJobExecution(jobExecution.getId()));

			Assertions.assertFalse(destroyed.get(), "Step-scoped beans were destroyed while the step was running");
		}
		finally {
			StepSynchronizationManager.release();
		}
		Assertions.assertTrue(destroyed.get());
	}

	@Test
	void testStopUnregistersTheStepExecutionWhenStoppingTheStepFails() throws Exception {
		StoppableTasklet tasklet = new StoppableTasklet() {
			@Override
			public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
				return RepeatStatus.FINISHED;
			}

			@Override
			public void stop() {
				throw new IllegalStateException("Planned failure");
			}

			@Override
			public void stop(StepExecution stepExecution) {
				throw new IllegalStateException("Planned failure");
			}
		};
		Job stoppableJob = new JobBuilder("stoppableJob", jobRepository)
			.start(new StepBuilder("step", jobRepository).tasklet(tasklet).build())
			.build();
		jobRegistry.register(stoppableJob);
		JobInstance jobInstance = jobRepository.createJobInstance(stoppableJob.getName(), new JobParameters());
		// freshly created executions are in STARTING status, i.e. running
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, new JobParameters(),
				new ExecutionContext());
		jobRepository.createStepExecution("step", jobExecution);
		try {
			Assertions.assertThrows(IllegalStateException.class,
					() -> jobOperator.stop(jobRepository.getJobExecution(jobExecution.getId())));

			Assertions.assertNull(StepSynchronizationManager.getContext());
		}
		finally {
			StepSynchronizationManager.close();
		}
	}

}
