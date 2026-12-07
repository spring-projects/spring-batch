/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;

import jakarta.jms.Message;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.jms.JmsItemReader;
import org.springframework.jms.core.JmsOperations;
import org.springframework.jms.core.JmsTemplate;

class JmsItemReaderTests {

	JmsItemReader<String> itemReader;

	@Test
	void testNoItemTypeSunnyDay() {
		JmsOperations jmsTemplate = mock();
		JmsItemReader<String> itemReader = new JmsItemReader<>(jmsTemplate);
		when(jmsTemplate.receiveAndConvert()).thenReturn("foo");

		assertEquals("foo", itemReader.read());
	}

	@Test
	void testSetItemTypeSunnyDay() {
		JmsOperations jmsTemplate = mock();
		JmsItemReader<String> itemReader = new JmsItemReader<>(jmsTemplate);
		when(jmsTemplate.receiveAndConvert()).thenReturn("foo");

		itemReader.setItemType(String.class);
		assertEquals("foo", itemReader.read());
	}

	@Test
	void testSetItemSubclassTypeSunnyDay() {
		JmsOperations jmsTemplate = mock();
		Date date = new java.sql.Date(0L);
		when(jmsTemplate.receiveAndConvert()).thenReturn(date);

		JmsItemReader<Date> itemReader = new JmsItemReader<>(jmsTemplate);
		itemReader.setItemType(Date.class);
		assertEquals(date, itemReader.read());

	}

	@Test
	void testSetItemTypeMismatch() {
		JmsOperations jmsTemplate = mock();
		when(jmsTemplate.receiveAndConvert()).thenReturn("foo");

		JmsItemReader<Date> itemReader = new JmsItemReader<>(jmsTemplate);
		itemReader.setItemType(Date.class);
		Exception exception = assertThrows(IllegalStateException.class, itemReader::read);
		assertTrue(exception.getMessage().contains("wrong type"));
	}

	@Test
	void testNextMessageSunnyDay() {
		JmsOperations jmsTemplate = mock();
		Message message = mock();
		when(jmsTemplate.receive()).thenReturn(message);

		JmsItemReader<Message> itemReader = new JmsItemReader<>(jmsTemplate);
		itemReader.setItemType(Message.class);
		assertEquals(message, itemReader.read());
	}

	@Test
	void testTemplateWithNoDefaultDestination() {
		JmsTemplate jmsTemplate = new JmsTemplate();
		jmsTemplate.setReceiveTimeout(100L);
		assertThrows(IllegalArgumentException.class, () -> new JmsItemReader<>(jmsTemplate));
	}

	@Test
	void testTemplateWithNoTimeout() {
		JmsTemplate jmsTemplate = new JmsTemplate();
		jmsTemplate.setDefaultDestinationName("foo");
		assertThrows(IllegalArgumentException.class, () -> new JmsItemReader<>(jmsTemplate));
	}

}
