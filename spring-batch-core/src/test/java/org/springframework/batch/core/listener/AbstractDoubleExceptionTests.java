/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 *
 */
public abstract class AbstractDoubleExceptionTests {

	@Test
	void testExceptionStringThrowable() throws Exception {
		Exception exception = getException("foo", new IllegalStateException(), new RuntimeException("bar"));
		assertEquals("foo", exception.getMessage().substring(0, 3));
	}

	public abstract Exception getException(String msg, RuntimeException cause, Throwable e) throws Exception;

}
