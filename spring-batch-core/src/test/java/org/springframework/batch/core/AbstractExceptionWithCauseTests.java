/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public abstract class AbstractExceptionWithCauseTests {

	@Test
	void testExceptionStringThrowable() throws Exception {
		Exception exception = getException("foo", new IllegalStateException());
		assertEquals("foo", exception.getMessage().substring(0, 3));
	}

	public abstract Exception getException(String msg, Throwable t) throws Exception;

}
