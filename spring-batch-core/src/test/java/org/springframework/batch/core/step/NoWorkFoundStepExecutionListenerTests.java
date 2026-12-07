/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;

/**
 * Tests for {@link NoWorkFoundStepExecutionListener}.
 */
class NoWorkFoundStepExecutionListenerTests {

	private final NoWorkFoundStepExecutionListener tested = new NoWorkFoundStepExecutionListener();

	@Test
	void noWork() {
		StepExecution stepExecution = new StepExecution("NoProcessingStep",
				new JobExecution(1L, new JobInstance(1L, "NoProcessingJob"), new JobParameters()));

		stepExecution.setExitStatus(ExitStatus.COMPLETED);
		stepExecution.setReadCount(0);

		ExitStatus exitStatus = tested.afterStep(stepExecution);
		assertEquals(ExitStatus.FAILED.getExitCode(), exitStatus.getExitCode());
	}

	@Test
	void workDone() {
		StepExecution stepExecution = new StepExecution("NoProcessingStep",
				new JobExecution(1L, new JobInstance(1L, "NoProcessingJob"), new JobParameters()));

		stepExecution.setReadCount(1);

		ExitStatus exitStatus = tested.afterStep(stepExecution);
		assertNull(exitStatus);
	}

}
