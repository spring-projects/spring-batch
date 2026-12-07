/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp.builder;

import org.junit.jupiter.api.Test;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.amqp.AmqpItemWriter;
import org.springframework.batch.infrastructure.item.amqp.builder.AmqpItemWriterBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
class AmqpItemWriterBuilderTests {

	@Test
	void testNullAmqpTemplate() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new AmqpItemWriterBuilder<Message>().build());
		assertEquals("amqpTemplate is required.", exception.getMessage());
	}

	@Test
	void voidTestWrite() throws Exception {
		AmqpTemplate amqpTemplate = mock();

		AmqpItemWriter<String> amqpItemWriter = new AmqpItemWriterBuilder<String>().amqpTemplate(amqpTemplate).build();
		amqpItemWriter.write(Chunk.of("foo", "bar"));
		verify(amqpTemplate).convertAndSend("foo");
		verify(amqpTemplate).convertAndSend("bar");
	}

}
