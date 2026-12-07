/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;

/**
 * @author Dave Syer
 * @author Glenn Renfro
 *
 */
class DelimitedLineAggregatorTests {

	private DelimitedLineAggregator<String[]> aggregator;

	@BeforeEach
	void setup() {
		aggregator = new DelimitedLineAggregator<>();
		aggregator.setFieldExtractor(item -> item);
	}

	@Test
	void testSetDelimiter() {
		aggregator.setDelimiter(";");
		assertEquals("foo;bar", aggregator.aggregate(new String[] { "foo", "bar" }));
	}

	@Test
	public void testSetDelimiterAndQuote() {
		aggregator.setDelimiter(";");
		aggregator.setQuoteCharacter("\"");
		assertEquals("\"foo\";\"bar\"", aggregator.aggregate(new String[] { "foo", "bar" }));
	}

	@Test
	void testAggregate() {
		assertEquals("foo,bar", aggregator.aggregate(new String[] { "foo", "bar" }));
	}

	@Test
	void testAggregateWithNull() {
		assertEquals("foo,,bar", aggregator.aggregate(new String[] { "foo", null, "bar" }));
	}

}
