/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.step.StepExecution;

/**
 * @author Dave Syer
 *
 */
class JobParameterExecutionContextCopyListenerTests {

	private final JobParameterExecutionContextCopyListener listener = new JobParameterExecutionContextCopyListener();

	private StepExecution stepExecution;

	@BeforeEach
	void createExecution() {
		JobParameters jobParameters = new JobParametersBuilder().addString("foo", "bar").toJobParameters();
		stepExecution = new StepExecution("foo", new JobExecution(1L, new JobInstance(123L, "job"), jobParameters));
	}

	@Test
	void testBeforeStep() {
		listener.beforeStep(stepExecution);
		assertEquals("bar", stepExecution.getExecutionContext().get("foo"));
	}

	@Test
	void testSetKeys() {
		listener.setKeys(new String[] {});
		listener.beforeStep(stepExecution);
		assertFalse(stepExecution.getExecutionContext().containsKey("foo"));
	}

}
