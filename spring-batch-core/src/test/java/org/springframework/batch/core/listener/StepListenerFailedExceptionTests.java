/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 * @author Michael Minella
 *
 */
class StepListenerFailedExceptionTests {

	@Test
	void testExceptionStringThrowable() {
		Exception exception = new StepListenerFailedException("foo", new IllegalStateException("bar"));
		assertEquals("foo", exception.getMessage().substring(0, 3));
	}

}
