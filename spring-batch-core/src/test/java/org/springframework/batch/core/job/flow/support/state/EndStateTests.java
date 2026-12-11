/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support.state;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.support.JobFlowExecutorSupport;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class EndStateTests {

	private JobExecution jobExecution;

	@BeforeEach
	void setUp() {
		jobExecution = new JobExecution(0L, new JobInstance(1L, "job"), JobParameters.EMPTY);
	}

	@Test
	void testHandleRestartSunnyDay() throws Exception {

		BatchStatus status = jobExecution.getStatus();

		EndState state = new EndState(FlowExecutionStatus.UNKNOWN, "end");
		state.handle(new JobFlowExecutorSupport() {
			@Override
			public JobExecution getJobExecution() {
				return jobExecution;
			}
		});

		assertEquals(status, jobExecution.getStatus());

	}

	@Test
	void testHandleOngoingSunnyDay() throws Exception {

		StepExecution stepExecution = new StepExecution(123L, "foo", jobExecution);
		jobExecution.addStepExecution(stepExecution);

		EndState state = new EndState(FlowExecutionStatus.UNKNOWN, "end");
		FlowExecutionStatus status = state.handle(new JobFlowExecutorSupport() {
			@Override
			public JobExecution getJobExecution() {
				return jobExecution;
			}
		});

		assertEquals(FlowExecutionStatus.UNKNOWN, status);

	}

}
