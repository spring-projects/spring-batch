/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.repeat.context;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.repeat.context.RepeatContextSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author dsyer
 *
 */
class RepeatContextSupportTests {

	private final List<String> list = new ArrayList<>();

	/**
	 * Test method for
	 * {@link RepeatContextSupport#registerDestructionCallback(java.lang.String, java.lang.Runnable)}.
	 */
	@Test
	void testDestructionCallbackSunnyDay() {
		RepeatContextSupport context = new RepeatContextSupport(null);
		context.setAttribute("foo", "FOO");
		context.registerDestructionCallback("foo", () -> list.add("bar"));
		context.close();
		assertEquals(1, list.size());
		assertEquals("bar", list.get(0));
	}

	/**
	 * Test method for
	 * {@link RepeatContextSupport#registerDestructionCallback(java.lang.String, java.lang.Runnable)}.
	 */
	@Test
	void testDestructionCallbackMissingAttribute() {
		RepeatContextSupport context = new RepeatContextSupport(null);
		context.registerDestructionCallback("foo", () -> list.add("bar"));
		context.close();
		// No check for the attribute before executing callback
		assertEquals(1, list.size());
	}

	/**
	 * Test method for
	 * {@link RepeatContextSupport#registerDestructionCallback(java.lang.String, java.lang.Runnable)}.
	 */
	@Test
	void testDestructionCallbackWithException() {
		RepeatContextSupport context = new RepeatContextSupport(null);
		context.setAttribute("foo", "FOO");
		context.setAttribute("bar", "BAR");
		context.registerDestructionCallback("bar", () -> {
			list.add("spam");
			throw new RuntimeException("fail!");
		});
		context.registerDestructionCallback("foo", () -> {
			list.add("bar");
			throw new RuntimeException("fail!");
		});
		Exception exception = assertThrows(RuntimeException.class, context::close);
		assertEquals("fail!", exception.getMessage());
		// ...but we do care that both were executed:
		assertEquals(2, list.size());
		assertTrue(list.contains("bar"));
		assertTrue(list.contains("spam"));
	}

}
