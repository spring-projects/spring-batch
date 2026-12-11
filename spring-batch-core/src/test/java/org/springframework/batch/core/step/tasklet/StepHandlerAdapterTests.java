/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;

/**
 * @author Dave Syer
 *
 */
class StepHandlerAdapterTests {

	private final MethodInvokingTaskletAdapter tasklet = new MethodInvokingTaskletAdapter();

	private Object result = null;

	private final StepExecution stepExecution = new StepExecution("systemCommandStep",
			new JobExecution(1L, new JobInstance(1L, "systemCommandJob"), JobParameters.EMPTY));

	public ExitStatus execute() {
		return ExitStatus.NOOP;
	}

	public Object process() {
		return result;
	}

	@BeforeEach
	void setUp() {
		tasklet.setTargetObject(this);
	}

	@Test
	void testExecuteWithExitStatus() throws Exception {
		tasklet.setTargetMethod("execute");
		StepContribution contribution = stepExecution.createStepContribution();
		tasklet.execute(contribution, null);
		assertEquals(ExitStatus.NOOP, contribution.getExitStatus());
	}

	@Test
	void testMapResultWithNull() throws Exception {
		tasklet.setTargetMethod("process");
		StepContribution contribution = stepExecution.createStepContribution();
		tasklet.execute(contribution, null);
		assertEquals(ExitStatus.COMPLETED, contribution.getExitStatus());
	}

	@Test
	void testMapResultWithNonNull() throws Exception {
		tasklet.setTargetMethod("process");
		this.result = "foo";
		StepContribution contribution = stepExecution.createStepContribution();
		tasklet.execute(contribution, null);
		assertEquals(ExitStatus.COMPLETED, contribution.getExitStatus());
	}

}
