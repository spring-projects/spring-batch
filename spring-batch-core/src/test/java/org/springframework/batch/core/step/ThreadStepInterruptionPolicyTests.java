/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobInterruptedException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Dave Syer
 *
 */
class ThreadStepInterruptionPolicyTests {

	private final ThreadStepInterruptionPolicy policy = new ThreadStepInterruptionPolicy();

	private final StepExecution context = new StepExecution("stepSupport", null);

	@Test
	void testCheckInterruptedNotComplete() {
		assertDoesNotThrow(() -> policy.checkInterrupted(context));
	}

	@Test
	void testCheckInterruptedComplete() {
		context.setTerminateOnly();
		Exception exception = assertThrows(JobInterruptedException.class, () -> policy.checkInterrupted(context));
		assertTrue(exception.getMessage().contains("interrupt"));
	}

}
