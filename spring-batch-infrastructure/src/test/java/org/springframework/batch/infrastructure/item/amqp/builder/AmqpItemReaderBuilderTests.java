/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp.builder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.batch.infrastructure.item.amqp.AmqpItemReader;
import org.springframework.batch.infrastructure.item.amqp.builder.AmqpItemReaderBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Glenn Renfro
 */
@ExtendWith(MockitoExtension.class)
class AmqpItemReaderBuilderTests {

	@Mock
	AmqpTemplate amqpTemplate;

	@Test
	void testNoItemType() {
		when(this.amqpTemplate.receiveAndConvert()).thenReturn("foo");

		final AmqpItemReader<String> amqpItemReader = new AmqpItemReaderBuilder<String>()
			.amqpTemplate(this.amqpTemplate)
			.build();
		assertEquals("foo", amqpItemReader.read());
	}

	@Test
	void testNonMessageItemType() {
		when(this.amqpTemplate.receiveAndConvert()).thenReturn("foo");

		final AmqpItemReader<String> amqpItemReader = new AmqpItemReaderBuilder<String>()
			.amqpTemplate(this.amqpTemplate)
			.itemType(String.class)
			.build();

		assertEquals("foo", amqpItemReader.read());
	}

	@Test
	void testMessageItemType() {
		final Message message = mock();

		when(this.amqpTemplate.receive()).thenReturn(message);

		final AmqpItemReader<Message> amqpItemReader = new AmqpItemReaderBuilder<Message>()
			.amqpTemplate(this.amqpTemplate)
			.itemType(Message.class)
			.build();

		assertEquals(message, amqpItemReader.read());
	}

	@Test
	void testNullAmqpTemplate() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new AmqpItemReaderBuilder<Message>().build());
		assertEquals("amqpTemplate is required.", exception.getMessage());
	}

}
