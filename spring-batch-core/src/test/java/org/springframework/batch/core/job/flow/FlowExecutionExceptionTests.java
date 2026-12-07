/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 *
 */
class FlowExecutionExceptionTests {

	/**
	 * Test method for {@link FlowExecutionException#FlowExecutionException(String)}.
	 */
	@Test
	void testFlowExecutionExceptionString() {
		FlowExecutionException exception = new FlowExecutionException("foo");
		assertEquals("foo", exception.getMessage());
	}

	/**
	 * Test method for
	 * {@link FlowExecutionException#FlowExecutionException(String, Throwable)}.
	 */
	@Test
	void testFlowExecutionExceptionStringThrowable() {
		FlowExecutionException exception = new FlowExecutionException("foo", new RuntimeException("bar"));
		assertEquals("foo", exception.getMessage());
		assertEquals("bar", exception.getCause().getMessage());
	}

}
