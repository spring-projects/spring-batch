/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.support.IteratorItemReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IteratorItemReaderTests {

	@Test
	void testIterable() {
		IteratorItemReader<String> reader = new IteratorItemReader<>(List.of("a", "b", "c"));
		assertEquals("a", reader.read());
		assertEquals("b", reader.read());
		assertEquals("c", reader.read());
		assertNull(reader.read());
	}

	@Test
	void testIterator() {
		IteratorItemReader<String> reader = new IteratorItemReader<>(List.of("a", "b", "c").iterator());
		assertEquals("a", reader.read());
		assertEquals("b", reader.read());
		assertEquals("c", reader.read());
		assertNull(reader.read());
	}

}
