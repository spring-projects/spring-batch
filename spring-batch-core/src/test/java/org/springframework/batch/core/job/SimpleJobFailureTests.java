/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job;

import org.springframework.batch.infrastructure.support.DatabaseType;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JdbcJobRepositoryFactoryBean;
import org.springframework.batch.core.step.StepSupport;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;

/**
 * Test suite for various failure scenarios during job processing.
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class SimpleJobFailureTests {

	private final SimpleJob job = new SimpleJob("job");

	private JobExecution execution;

	@BeforeEach
	void init() throws Exception {
		EmbeddedDatabase embeddedDatabase = new EmbeddedDatabaseBuilder()
			.addScript(DatabaseType.HSQL.getProductSchemaDrop())
			.addScript(DatabaseType.HSQL.getProductSchema())
			.generateUniqueName(true)
			.build();
		JdbcJobRepositoryFactoryBean factory = new JdbcJobRepositoryFactoryBean();
		factory.setDataSource(embeddedDatabase);
		factory.setTransactionManager(new JdbcTransactionManager(embeddedDatabase));
		factory.afterPropertiesSet();
		JobRepository jobRepository = factory.getObject();
		job.setJobRepository(jobRepository);
		JobParameters jobParameters = JobParameters.EMPTY;
		JobInstance jobInstance = jobRepository.createJobInstance("job", jobParameters);
		execution = jobRepository.createJobExecution(jobInstance, jobParameters, new ExecutionContext());
	}

	@Test
	void testStepFailure() throws JobInterruptedException {
		job.setSteps(Arrays.<Step>asList(new StepSupport("step")));
		job.execute(execution);
		assertEquals(BatchStatus.FAILED, execution.getStatus());
	}

	@Test
	void testStepStatusUnknown() throws JobInterruptedException {
		job.setSteps(Arrays.<Step>asList(new StepSupport("step1") {
			@Override
			public void execute(StepExecution stepExecution)
					throws JobInterruptedException, UnexpectedJobExecutionException {
				// This is what happens if the repository meta-data cannot be updated
				stepExecution.setStatus(BatchStatus.UNKNOWN);
				stepExecution.setTerminateOnly();
			}
		}, new StepSupport("step2")));
		job.execute(execution);
		assertEquals(BatchStatus.UNKNOWN, execution.getStatus());
		assertEquals(1, execution.getStepExecutions().size());
	}

}
