/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import org.springframework.util.StringUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class RecursiveCollectionLineAggregatorTests {

	private final RecursiveCollectionLineAggregator<String> aggregator = new RecursiveCollectionLineAggregator<>();

	@Test
	void testSetDelegateAndPassEmptyCollection() {
		aggregator.setDelegate(item -> "bar");
		assertEquals("", aggregator.aggregate(Collections.emptyList()));
	}

	@Test
	void testSetDelegateAndPassInString() {
		aggregator.setDelegate(item -> "bar");
		assertEquals("bar", aggregator.aggregate(Collections.singleton("foo")));
	}

	@Test
	void testAggregateListWithDefaultLineSeparator() {
		String result = aggregator.aggregate(Arrays.asList(StringUtils.commaDelimitedListToStringArray("foo,bar")));
		String[] array = StringUtils.delimitedListToStringArray(result, System.lineSeparator());
		assertEquals("foo", array[0]);
		assertEquals("bar", array[1]);
	}

	@Test
	void testAggregateListWithCustomLineSeparator() {
		aggregator.setLineSeparator("#");
		String result = aggregator.aggregate(Arrays.asList(StringUtils.commaDelimitedListToStringArray("foo,bar")));
		String[] array = StringUtils.delimitedListToStringArray(result, "#");
		assertEquals("foo", array[0]);
		assertEquals("bar", array[1]);
	}

}
