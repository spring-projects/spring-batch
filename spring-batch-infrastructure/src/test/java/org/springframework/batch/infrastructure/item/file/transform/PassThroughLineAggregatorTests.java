/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.LineAggregator;
import org.springframework.batch.infrastructure.item.file.transform.PassThroughLineAggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PassThroughLineAggregatorTests {

	private final LineAggregator<Object> mapper = new PassThroughLineAggregator<>();

	@Test
	void testUnmapItemAsFieldSet() {
		Object item = new Object();
		assertEquals(item.toString(), mapper.aggregate(item));
	}

	@Test
	void testUnmapItemAsString() {
		assertEquals("foo", mapper.aggregate("foo"));
	}

}
