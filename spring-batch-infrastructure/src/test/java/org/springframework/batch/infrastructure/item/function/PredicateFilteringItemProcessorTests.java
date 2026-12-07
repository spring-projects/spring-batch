/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.function.PredicateFilteringItemProcessor;

/**
 * Test class for {@link PredicateFilteringItemProcessor}.
 *
 * @author Mahmoud Ben Hassine
 */
class PredicateFilteringItemProcessorTests {

	@Test
	void testMandatoryPredicate() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new PredicateFilteringItemProcessor<String>(null),
				"A predicate is required");
	}

	@Test
	void testProcess() throws Exception {
		// given
		PredicateFilteringItemProcessor<String> processor = new PredicateFilteringItemProcessor<>(
				item -> item.startsWith("foo"));

		// when & then
		Assertions.assertNull(processor.process("foo1"));
		Assertions.assertNull(processor.process("foo2"));
		Assertions.assertEquals("bar", processor.process("bar"));
	}

}