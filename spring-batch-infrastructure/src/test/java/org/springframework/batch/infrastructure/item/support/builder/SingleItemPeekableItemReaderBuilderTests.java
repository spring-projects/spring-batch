/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.item.support.SingleItemPeekableItemReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Glenn Renfro
 */
class SingleItemPeekableItemReaderBuilderTests {

	/**
	 * Test method to validate builder creates a
	 * {@link SingleItemPeekableItemReader#peek()} with expected peek and read behavior.
	 */
	@Test
	void testPeek() throws Exception {
		SingleItemPeekableItemReader<String> reader = new SingleItemPeekableItemReaderBuilder<String>()
			.delegate(new ListItemReader<>(Arrays.asList("a", "b")))
			.build();
		assertEquals("a", reader.peek());
		assertEquals("a", reader.read());
		assertEquals("b", reader.read());
		assertNull(reader.peek());
		assertNull(reader.read());
	}

	/**
	 * Test method to validate that an {@link IllegalArgumentException} is thrown if the
	 * delegate is not set in the builder.
	 */
	@Test
	void testValidation() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new SingleItemPeekableItemReaderBuilder<Foo>().build());
		assertEquals("A delegate is required", exception.getMessage());
	}

}
