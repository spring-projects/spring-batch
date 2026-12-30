/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test;

import org.springframework.batch.infrastructure.support.DatabaseType;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.support.JdbcTransactionManager;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author mminella
 * @author Mahmoud Ben Hassine
 */
// TODO remove in 6.2 when JobLauncherTestUtils is removed
@SpringBatchTest
class JobLauncherTestUtilsTests {

	@Autowired
	private JobLauncherTestUtils testUtils;

	@Test
	void testJobExecutionWithDeprecatedLauncher() throws Exception {
		JobExecution execution = testUtils.launchJob();

		assertEquals(ExitStatus.COMPLETED, execution.getExitStatus());
	}

	@Test
	void testStepExecutionWithDeprecatedLauncher() {
		JobExecution execution = testUtils.launchStep("step1");

		assertEquals(ExitStatus.COMPLETED, execution.getExitStatus());
	}

	@Configuration
	@EnableBatchProcessing
	@EnableJdbcJobRepository
	static class TestJobConfiguration {

		@Bean
		public Step step(JobRepository jobRepository, JdbcTransactionManager transactionManager) {
			Tasklet tasklet = (contribution, chunkContext) -> RepeatStatus.FINISHED;
			return new StepBuilder("step1", jobRepository).tasklet(tasklet, transactionManager).build();
		}

		@Bean
		public Job job(JobRepository jobRepository, Step step) {
			return new JobBuilder("job", jobRepository).start(step).build();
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
