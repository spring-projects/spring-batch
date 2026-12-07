/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.function.ConsumerItemWriter;

/**
 * Test class for {@link ConsumerItemWriter}.
 *
 * @author Mahmoud Ben Hassine
 */
class ConsumerItemWriterTests {

	private final List<String> items = new ArrayList<>();

	private final Consumer<String> consumer = items::add;

	@Test
	void testMandatoryConsumer() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new ConsumerItemWriter<String>(null),
				"A consumer is required");
	}

	@Test
	void testWrite() throws Exception {
		// given
		Chunk<String> chunk = Chunk.of("foo", "bar");
		ConsumerItemWriter<String> consumerItemWriter = new ConsumerItemWriter<>(this.consumer);

		// when
		consumerItemWriter.write(chunk);

		// then
		Assertions.assertIterableEquals(chunk, this.items);
	}

}