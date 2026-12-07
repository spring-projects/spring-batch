/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.context;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.context.RepeatContextCounter;
import org.springframework.batch.infrastructure.repeat.context.RepeatContextSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepeatContextCounterTests {

	private final RepeatContext parent = new RepeatContextSupport(null);

	private final RepeatContext context = new RepeatContextSupport(parent);

	@Test
	void testAttributeCreated() {
		new RepeatContextCounter(context, "FOO");
		assertTrue(context.hasAttribute("FOO"));
	}

	@Test
	void testAttributeCreatedWithNullParent() {
		new RepeatContextCounter(parent, "FOO", true);
		assertTrue(parent.hasAttribute("FOO"));
	}

	@Test
	void testVanillaIncrement() {
		RepeatContextCounter counter = new RepeatContextCounter(context, "FOO");
		assertEquals(0, counter.getCount());
		counter.increment(1);
		assertEquals(1, counter.getCount());
		counter.increment(2);
		assertEquals(3, counter.getCount());
	}

	@Test
	void testAttributeCreatedInParent() {
		new RepeatContextCounter(context, "FOO", true);
		assertFalse(context.hasAttribute("FOO"));
		assertTrue(parent.hasAttribute("FOO"));
	}

	@Test
	void testParentIncrement() {
		RepeatContextCounter counter = new RepeatContextCounter(context, "FOO", true);
		assertEquals(0, counter.getCount());
		counter.increment(1);
		// now get new context with same parent
		counter = new RepeatContextCounter(new RepeatContextSupport(parent), "FOO", true);
		assertEquals(1, counter.getCount());
		counter.increment(2);
		assertEquals(3, counter.getCount());
	}

}
