/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.exception;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.repeat.exception.CompositeExceptionHandler;
import org.springframework.batch.infrastructure.repeat.exception.ExceptionHandler;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CompositeExceptionHandlerTests {

	private final CompositeExceptionHandler handler = new CompositeExceptionHandler();

	@Test
	void testNewHandler() {
		assertDoesNotThrow(() -> handler.handleException(null, new RuntimeException()));
	}

	@Test
	void testDelegation() throws Throwable {
		final List<String> list = new ArrayList<>();
		handler.setHandlers(new ExceptionHandler[] { (context, throwable) -> list.add("1"),
				(context, throwable) -> list.add("2") });
		handler.handleException(null, new RuntimeException());
		assertEquals(2, list.size());
		assertEquals("1", list.get(0));
		assertEquals("2", list.get(1));
	}

}
