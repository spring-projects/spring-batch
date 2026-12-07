/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Arrays;
import java.util.Iterator;

import org.junit.jupiter.api.Test;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class OrderedCompositeTests {

	private final OrderedComposite<Object> list = new OrderedComposite<>();

	@Test
	void testSetItems() {
		list.setItems(Arrays.asList(new Object[] { "1", "2" }));
		Iterator<Object> iterator = list.iterator();
		assertEquals("1", iterator.next());
		assertEquals("2", iterator.next());
	}

	@Test
	void testSetSameObject() {
		list.setItems(Arrays.asList(new Object[] { "1", "1" }));
		Iterator<Object> iterator = list.iterator();
		assertEquals("1", iterator.next());
		assertFalse(iterator.hasNext());
	}

	@Test
	void testAdd() {
		list.setItems(Arrays.asList((Object) "1"));
		list.add("3");
		Iterator<Object> iterator = list.iterator();
		assertEquals("1", iterator.next());
		assertEquals("3", iterator.next());
	}

	@Test
	void testAddOrdered() {
		list.setItems(Arrays.asList((Object) "1"));
		list.add((Ordered) () -> 0);
		Iterator<Object> iterator = list.iterator();
		iterator.next();
		assertEquals("1", iterator.next());
	}

	@Test
	void testAddMultipleOrdered() {
		list.setItems(Arrays.asList((Object) "1"));
		list.add((Ordered) () -> 1);
		list.add((Ordered) () -> 0);
		Iterator<Object> iterator = list.iterator();
		assertEquals(0, ((Ordered) iterator.next()).getOrder());
		assertEquals(1, ((Ordered) iterator.next()).getOrder());
		assertEquals("1", iterator.next());
	}

	@Test
	void testAddDuplicateOrdered() {
		list.setItems(Arrays.asList((Object) "1"));
		list.add((Ordered) () -> 1);
		list.add((Ordered) () -> 1);
		Iterator<Object> iterator = list.iterator();
		assertEquals(1, ((Ordered) iterator.next()).getOrder());
		assertEquals(1, ((Ordered) iterator.next()).getOrder());
		assertEquals("1", iterator.next());
	}

	@Test
	void testAddAnnotationOrdered() {
		list.add((Ordered) () -> 1);
		OrderedObject item = new OrderedObject();
		list.add(item);
		Iterator<Object> iterator = list.iterator();
		assertEquals(item, iterator.next());
	}

	@Order(0)
	private static class OrderedObject {

	}

}
