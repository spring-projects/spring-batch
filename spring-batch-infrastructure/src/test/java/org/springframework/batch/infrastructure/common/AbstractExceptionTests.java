/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public abstract class AbstractExceptionTests {

	@Test
	void testExceptionString() {
		Exception exception = getException("foo");
		assertEquals("foo", exception.getMessage());
	}

	@Test
	void testExceptionStringThrowable() {
		Exception exception = getException("foo", new IllegalStateException());
		assertEquals("foo", exception.getMessage().substring(0, 3));
	}

	protected abstract Exception getException(String msg);

	protected abstract Exception getException(String msg, Throwable t);

}
