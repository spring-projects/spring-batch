/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;

class ExecutionContextTestUtilsTests {

	@Test
	void testFromJob() {
		Date date = new Date();
		JobExecution jobExecution = MetaDataInstanceFactory.createJobExecution();
		jobExecution.getExecutionContext().put("foo", date);
		Date result = ExecutionContextTestUtils.getValueFromJob(jobExecution, "foo");
		assertEquals(date, result);
	}

	@Test
	void testFromStepInJob() {
		Date date = new Date();
		JobExecution jobExecution = MetaDataInstanceFactory.createJobExecutionWithStepExecutions(123L,
				Arrays.asList("foo", "bar"));
		StepExecution stepExecution = MetaDataInstanceFactory.createStepExecution(jobExecution, "spam", 1L);
		stepExecution.getExecutionContext().put("foo", date);
		jobExecution.addStepExecution(stepExecution);
		Date result = ExecutionContextTestUtils.getValueFromStepInJob(jobExecution, "spam", "foo");
		assertEquals(date, result);
	}

	@Test
	void testFromStepInJobNoSuchStep() {
		JobExecution jobExecution = MetaDataInstanceFactory.createJobExecutionWithStepExecutions(123L,
				Arrays.asList("foo", "bar"));
		assertThrows(IllegalArgumentException.class,
				() -> ExecutionContextTestUtils.getValueFromStepInJob(jobExecution, "spam", "foo"));
	}

	@Test
	void testFromStep() {
		Date date = new Date();
		StepExecution stepExecution = MetaDataInstanceFactory.createStepExecution();
		stepExecution.getExecutionContext().put("foo", date);
		Date result = ExecutionContextTestUtils.getValueFromStep(stepExecution, "foo");
		assertEquals(date, result);
	}

}
