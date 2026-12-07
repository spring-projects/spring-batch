/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.support.ListItemReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ListItemReaderTests {

	@Test
	void testNext() {
		ListItemReader<String> reader = new ListItemReader<>(List.of("a", "b", "c"));
		assertEquals("a", reader.read());
		assertEquals("b", reader.read());
		assertEquals("c", reader.read());
		assertNull(reader.read());
	}

	@Test
	void testChangeList() {
		List<String> list = new ArrayList<>(List.of("a", "b", "c"));
		ListItemReader<String> reader = new ListItemReader<>(list);
		assertEquals("a", reader.read());
		list.clear();
		assertEquals(0, list.size());
		assertEquals("b", reader.read());
	}

}
