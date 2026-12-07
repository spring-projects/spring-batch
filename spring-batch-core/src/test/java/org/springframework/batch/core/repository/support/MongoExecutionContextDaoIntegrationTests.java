/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.support;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.repository.dao.JobExecutionDao;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.dao.ExecutionContextDao;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Henning Pöttker
 * @author Yanming Zhou
 */
public class MongoExecutionContextDaoIntegrationTests extends AbstractMongoDBDaoIntegrationTests {

	@Test
	void testGetJobExecutionWithEmptyResult(@Autowired ExecutionContextDao executionContextDao) {
		// given
		JobInstance jobInstance = new JobInstance(1, "job");
		JobExecution jobExecution = new JobExecution(12345678L, jobInstance, new JobParameters());

		// when
		ExecutionContext actual = executionContextDao.getExecutionContext(jobExecution);

		// then
		assertNotNull(actual);
		assertTrue(actual.isEmpty());
	}

	@Test
	void testSaveJobExecution(@Autowired JobOperator jobOperator, @Autowired Job job,
			@Autowired ExecutionContextDao executionContextDao) throws Exception {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "testSaveJobExecution")
			.addLocalDateTime("runtime", LocalDateTime.now())
			.toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		// when
		jobExecution.getExecutionContext().putString("foo", "bar");
		executionContextDao.saveExecutionContext(jobExecution);
		ExecutionContext actual = executionContextDao.getExecutionContext(jobExecution);

		// then
		assertTrue(actual.containsKey("foo"));
		assertEquals("bar", actual.get("foo"));
	}

	@Test
	void testGetStepExecutionWithEmptyResult(@Autowired ExecutionContextDao executionContextDao) {
		// given
		JobInstance jobInstance = new JobInstance(1, "job");
		JobExecution jobExecution = new JobExecution(12345678L, jobInstance, new JobParameters());
		StepExecution stepExecution = new StepExecution(23456789L, "step", jobExecution);

		// when
		ExecutionContext actual = executionContextDao.getExecutionContext(stepExecution);

		// then
		assertNotNull(actual);
		assertTrue(actual.isEmpty());
	}

	@Test
	void testSaveStepExecution(@Autowired JobOperator jobOperator, @Autowired Job job,
			@Autowired ExecutionContextDao executionContextDao) throws Exception {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "testSaveJobExecution")
			.addLocalDateTime("runtime", LocalDateTime.now())
			.toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);
		StepExecution stepExecution = jobExecution.getStepExecutions().stream().findFirst().orElseThrow();

		// when
		stepExecution.getExecutionContext().putString("foo", "bar");
		executionContextDao.saveExecutionContext(stepExecution);
		ExecutionContext actual = executionContextDao.getExecutionContext(stepExecution);

		// then
		assertTrue(actual.containsKey("foo"));
		assertEquals("bar", actual.get("foo"));
	}

	@Test
	void testDeleteExecutionContext(@Autowired JobOperator jobOperator, @Autowired Job job,
			@Autowired ExecutionContextDao executionContextDao) throws Exception {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo")
			.addLocalDateTime("runtime", LocalDateTime.now())
			.toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);
		StepExecution stepExecution = jobExecution.getStepExecutions().stream().findFirst().orElseThrow();

		// when
		executionContextDao.deleteExecutionContext(jobExecution);
		executionContextDao.deleteExecutionContext(stepExecution);

		// then
		ExecutionContext updatedJobExecutionContext = executionContextDao.getExecutionContext(jobExecution);
		ExecutionContext updatedStepExecutionContext = executionContextDao.getExecutionContext(stepExecution);
		assertTrue(updatedJobExecutionContext.isEmpty());
		assertTrue(updatedStepExecutionContext.isEmpty());
	}

}
