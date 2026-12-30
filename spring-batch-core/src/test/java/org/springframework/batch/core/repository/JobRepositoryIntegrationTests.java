/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import org.springframework.batch.infrastructure.support.DatabaseType;
import java.util.Set;

import javax.sql.DataSource;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class JobRepositoryIntegrationTests {

	// Issue https://github.com/spring-projects/spring-batch/issues/5104
	@Test
	void testFindRunningJobExecutions(@Autowired JobOperator jobOperator, @Autowired JobRepository jobRepository,
			@Autowired Job job) throws Exception {
		// Start a job execution
		JobExecution jobExecution = jobOperator.start(job, new JobParameters());
		Assertions.assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());

		// Find running job executions, none at this point
		Set<JobExecution> runningExecutions = jobRepository.findRunningJobExecutions(job.getName());

		// then
		Assertions.assertTrue(runningExecutions.isEmpty());
	}

	@Configuration
	@EnableBatchProcessing
	@EnableJdbcJobRepository
	static class JobConfiguration {

		@Bean
		public Job job(JobRepository jobRepository) {
			Tasklet tasklet = (contribution, chunkContext) -> RepeatStatus.FINISHED;
			TaskletStep step = new StepBuilder("step", jobRepository).tasklet(tasklet).build();
			return new JobBuilder(jobRepository).start(step).build();
		}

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

	}

}
