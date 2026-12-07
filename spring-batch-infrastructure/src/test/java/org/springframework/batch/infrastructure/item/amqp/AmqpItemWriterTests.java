/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp;

import org.junit.jupiter.api.Test;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.amqp.AmqpItemWriter;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/**
 * <p>
 * Test cases around {@link AmqpItemWriter}.
 * </p>
 *
 * @author Chris Schaefer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 */
class AmqpItemWriterTests {

	@Test
	void testNullAmqpTemplate() {
		assertThrows(IllegalArgumentException.class, () -> new AmqpItemWriter<String>(null));
	}

	@Test
	void voidTestWrite() throws Exception {
		AmqpTemplate amqpTemplate = mock();

		amqpTemplate.convertAndSend("foo");

		amqpTemplate.convertAndSend("bar");

		AmqpItemWriter<String> amqpItemWriter = new AmqpItemWriter<>(amqpTemplate);
		amqpItemWriter.write(Chunk.of("foo", "bar"));

	}

}
