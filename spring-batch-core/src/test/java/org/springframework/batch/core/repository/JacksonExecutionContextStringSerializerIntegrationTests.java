/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import org.springframework.batch.infrastructure.support.DatabaseType;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.dao.JacksonExecutionContextStringSerializer;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.support.JdbcTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JacksonExecutionContextStringSerializerIntegrationTests {

	@Test
	void testExecutionContextSerializationDeserializationRoundTrip() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(JobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);
		JobParameters jobParameters = JobParameters.EMPTY;

		// when
		JobExecution jobExecution = jobOperator.start(job, jobParameters);
		JobExecution restartedExecution = jobOperator.restart(jobExecution);

		// then
		assertEquals(BatchStatus.FAILED, jobExecution.getStatus());
		assertEquals(true, jobExecution.getStepExecutions().iterator().next().getExecutionContext().get("failed"));
		assertEquals(BatchStatus.COMPLETED, restartedExecution.getStatus());
		assertEquals(false,
				restartedExecution.getStepExecutions().iterator().next().getExecutionContext().get("failed"));

	}

	@Configuration
	@EnableBatchProcessing
	@EnableJdbcJobRepository(executionContextSerializerRef = "serializer")
	static class JobConfiguration {

		@Bean
		public Step step(JobRepository jobRepository, Tasklet tasklet) {
			return new StepBuilder("step", jobRepository).tasklet(tasklet).build();
		}

		@Bean
		public Tasklet tasklet() {
			return new Tasklet() {
				private boolean shouldFail = true;

				@Override
				public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
					if (shouldFail) {
						shouldFail = false;
						contribution.getStepExecution().getExecutionContext().put("failed", true);
						throw new Exception("Expected failure");
					}
					contribution.getStepExecution().getExecutionContext().put("failed", false);
					return RepeatStatus.FINISHED;
				}
			};
		}

		@Bean
		public Job job(JobRepository jobRepository, Step step) {
			return new JobBuilder("job", jobRepository).start(step).build();
		}

		@Bean
		public JacksonExecutionContextStringSerializer serializer() {
			return new JacksonExecutionContextStringSerializer();
		}

		@Bean
		public DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().addScript(DatabaseType.HSQL.getProductSchemaDrop())
				.addScript(DatabaseType.HSQL.getProductSchema())
				.generateUniqueName(true)
				.build();
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

	}

}
