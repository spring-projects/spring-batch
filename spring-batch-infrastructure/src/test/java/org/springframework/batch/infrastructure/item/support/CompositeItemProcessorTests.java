/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.support.CompositeItemProcessor;

/**
 * Tests for {@link CompositeItemProcessor}.
 *
 * @author Robert Kasanicky
 * @author Will Schipp
 */
class CompositeItemProcessorTests {

	private final CompositeItemProcessor<Object, Object> composite = new CompositeItemProcessor<>();

	private ItemProcessor<Object, Object> processor1;

	private ItemProcessor<Object, Object> processor2;

	@BeforeEach
	void setUp() throws Exception {
		processor1 = mock();
		processor2 = mock();

		composite.setDelegates(Arrays.asList(processor1, processor2));

		composite.afterPropertiesSet();
	}

	/**
	 * Regular usage scenario - item is passed through the processing chain, return value
	 * of the of the last transformation is returned by the composite.
	 */
	@Test
	void testTransform() throws Exception {
		Object item = new Object();
		Object itemAfterFirstTransformation = new Object();
		Object itemAfterSecondTransformation = new Object();

		when(processor1.process(item)).thenReturn(itemAfterFirstTransformation);

		when(processor2.process(itemAfterFirstTransformation)).thenReturn(itemAfterSecondTransformation);

		assertSame(itemAfterSecondTransformation, composite.process(item));

	}

	/**
	 * Test that the CompositeItemProcessor can work with generic types for the
	 * ItemProcessor delegates.
	 */
	@Test
	@SuppressWarnings("unchecked")
	void testItemProcessorGenerics() throws Exception {
		CompositeItemProcessor<String, String> composite = new CompositeItemProcessor<>();
		final ItemProcessor<String, Integer> processor1 = mock();
		final ItemProcessor<Integer, String> processor2 = mock();
		composite.setDelegates(Arrays.asList(processor1, processor2));

		composite.afterPropertiesSet();

		when(processor1.process("input")).thenReturn(5);

		when(processor2.process(5)).thenReturn("output");

		assertEquals("output", composite.process("input"));

	}

	@Test
	void testFilteredItemInFirstProcessor() throws Exception {

		Object item = new Object();
		when(processor1.process(item)).thenReturn(null);
		assertNull(composite.process(item));
	}

}
