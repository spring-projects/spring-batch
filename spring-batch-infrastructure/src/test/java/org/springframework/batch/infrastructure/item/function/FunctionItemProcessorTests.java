/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Function;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.function.FunctionItemProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Michael Minella
 */
class FunctionItemProcessorTests {

	private final Function<Object, String> function = Object::toString;

	@Test
	void testConstructorValidation() {
		assertThrows(IllegalArgumentException.class, () -> new FunctionItemProcessor<>(null));
	}

	@Test
	void testFunctionItemProcessor() throws Exception {
		ItemProcessor<Object, String> itemProcessor = new FunctionItemProcessor<>(this.function);

		assertEquals("1", itemProcessor.process(1L));
		assertEquals("foo", itemProcessor.process("foo"));
	}

}
