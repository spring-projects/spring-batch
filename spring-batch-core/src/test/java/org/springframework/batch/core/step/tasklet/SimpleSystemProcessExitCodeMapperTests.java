/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;

/**
 * Tests for {@link SimpleSystemProcessExitCodeMapper}.
 */
class SimpleSystemProcessExitCodeMapperTests {

	private final SimpleSystemProcessExitCodeMapper mapper = new SimpleSystemProcessExitCodeMapper();

	/**
	 * 0 -> ExitStatus.COMPLETED else -> ExitStatus.FAILED
	 */
	@Test
	void testMapping() {
		assertEquals(ExitStatus.COMPLETED, mapper.getExitStatus(0));
		assertEquals(ExitStatus.FAILED, mapper.getExitStatus(1));
		assertEquals(ExitStatus.FAILED, mapper.getExitStatus(-1));
	}

}
