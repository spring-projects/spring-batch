/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 * 
 */
class JobExecutionNotRunningExceptionTests {

	@Test
	void testExceptionString() {
		Exception exception = new JobExecutionNotRunningException("foo");
		assertEquals("foo", exception.getMessage());
	}

}
