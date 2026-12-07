/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public abstract class AbstractExceptionTests extends AbstractExceptionWithCauseTests {

	@Test
	void testExceptionString() throws Exception {
		Exception exception = getException("foo");
		assertEquals("foo", exception.getMessage());
	}

	public abstract Exception getException(String msg) throws Exception;

}
