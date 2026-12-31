/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import java.util.concurrent.atomic.AtomicBoolean;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.support.DatabaseType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Mahmoud Ben Hassine
 * @author Sukanth Gunda
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringJUnitConfig
class PostgreSQLJobRepositoryIntegrationTests {

	// TODO find the best way to externalize and manage image versions
	private static final DockerImageName POSTGRESQL_IMAGE = DockerImageName.parse("postgres:19.0");

	@Container
	public static PostgreSQLContainer postgres = new PostgreSQLContainer(POSTGRESQL_IMAGE);

	@Autowired
	private DataSource dataSource;

	@Autowired
	private JobOperator jobOperator;

	@Autowired
	private Job job;

	@Autowired
	private JobRepository jobRepository;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@BeforeEach
	void setUp() {
		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new ClassPathResource(DatabaseType.POSTGRES.getProductSchemaDrop()));
		databasePopulator.addScript(new ClassPathResource(DatabaseType.POSTGRES.getProductSchema()));
		databasePopulator.execute(this.dataSource);
	}

	@Test
	void testJobExecution() throws Exception {
		// given
		JobParameters jobParameters = new JobParametersBuilder().toJobParameters();

		// when
		JobExecution jobExecution = this.jobOperator.start(this.job, jobParameters);

		// then
		assertNotNull(jobExecution);
		assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());
	}

	@ParameterizedTest
	@ValueSource(booleans = { false, true })
	void failureWithNulInExitDescriptionCanBeRestarted(boolean flowJob) throws Exception {
		AtomicBoolean fail = new AtomicBoolean(true);
		Step step = new StepBuilder("failingStep", this.jobRepository).tasklet((contribution, context) -> {
			if (fail.getAndSet(false)) {
				throw new IllegalStateException("before\0after");
			}
			return RepeatStatus.FINISHED;
		}, this.transactionManager).build();
		JobBuilder builder = new JobBuilder("failingJob", this.jobRepository);
		Job job = flowJob ? builder.flow(step).end().build() : builder.start(step).build();
		JobParameters parameters = new JobParameters();

		JobExecution execution = this.jobOperator.start(job, parameters);

		// Check persisted metadata even if the in-memory job already reports FAILED.
		JobExecution stored = this.jobRepository.getJobExecution(execution.getId());
		assertNotNull(stored);
		assertEquals(BatchStatus.FAILED, stored.getStatus());
		assertNotNull(stored.getEndTime());
		StepExecution storedStep = stored.getStepExecutions().iterator().next();
		assertEquals(BatchStatus.FAILED, storedStep.getStatus());
		assertNotNull(storedStep.getEndTime());
		assertTrue(storedStep.getExitStatus().getExitDescription().contains("before\uFFFDafter"));

		JobExecution restarted = this.jobOperator.start(job, parameters);
		assertEquals(stored.getJobInstance().getId(), restarted.getJobInstance().getId());
		assertEquals(BatchStatus.COMPLETED, restarted.getStatus());
	}

	@Configuration
	@EnableBatchProcessing
	@EnableJdbcJobRepository
	static class TestConfiguration {

		@Bean
		public DataSource dataSource() throws Exception {
			PGSimpleDataSource datasource = new PGSimpleDataSource();
			datasource.setURL(postgres.getJdbcUrl());
			datasource.setUser(postgres.getUsername());
			datasource.setPassword(postgres.getPassword());
			return datasource;
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

		@Bean
		public Job job(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
			return new JobBuilder("job", jobRepository)
				.start(new StepBuilder("step", jobRepository)
					.tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
					.build())
				.build();
		}

	}

}
