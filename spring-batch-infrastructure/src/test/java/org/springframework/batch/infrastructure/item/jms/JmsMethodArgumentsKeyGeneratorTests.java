/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.jms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.jms.Message;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.jms.JmsItemReader;
import org.springframework.batch.infrastructure.item.jms.JmsMethodArgumentsKeyGenerator;
import org.springframework.jms.core.JmsTemplate;

/**
 * @author Dave Syer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 *
 */
class JmsMethodArgumentsKeyGeneratorTests {

	private final JmsMethodArgumentsKeyGenerator methodArgumentsKeyGenerator = new JmsMethodArgumentsKeyGenerator();

	@Test
	void testGetKeyFromMessage() throws Exception {
		Message message = mock();
		JmsTemplate jmsTemplate = mock();
		when(message.getJMSMessageID()).thenReturn("foo");
		when(jmsTemplate.getReceiveTimeout()).thenReturn(1000L);
		when(jmsTemplate.getDefaultDestinationName()).thenReturn("destination");

		JmsItemReader<Message> itemReader = new JmsItemReader<>(jmsTemplate);
		itemReader.setItemType(Message.class);
		assertEquals("foo", methodArgumentsKeyGenerator.getKey(new Object[] { message }));

	}

	@Test
	void testGetKeyFromNonMessage() {
		assertEquals("foo", methodArgumentsKeyGenerator.getKey(new Object[] { "foo" }));
	}

}
