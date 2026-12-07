/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.common.AbstractExceptionTests;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlatFileParseExceptionTests extends AbstractExceptionTests {

	@Override
	protected Exception getException(String msg) {
		return new FlatFileParseException(msg, "bar");
	}

	@Override
	protected Exception getException(String msg, Throwable t) {
		return new FlatFileParseException(msg, t, "bar", 100);
	}

	@Test
	void testMessageInputLineCount() {
		FlatFileParseException exception = new FlatFileParseException("foo", "bar", 100);
		assertEquals("foo", exception.getMessage());
		assertEquals("bar", exception.getInput());
		assertEquals(100, exception.getLineNumber());
	}

}
