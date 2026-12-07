/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NoSuchStepExceptionTests {

	@Test
	void testNoSuchStepExecutionExceptionString() {
		NoSuchStepException exception = new NoSuchStepException("foo");
		assertEquals("foo", exception.getMessage());
	}

}
