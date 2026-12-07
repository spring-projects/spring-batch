/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.jms.JmsItemWriter;
import org.springframework.jms.core.JmsOperations;
import org.springframework.jms.core.JmsTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class JmsItemWriterTests {

	@Test
	void testNoItemTypeSunnyDay() throws Exception {
		JmsOperations jmsTemplate = mock();
		jmsTemplate.convertAndSend("foo");
		jmsTemplate.convertAndSend("bar");

		JmsItemWriter<String> itemWriter = new JmsItemWriter<>(jmsTemplate);
		itemWriter.write(Chunk.of("foo", "bar"));
	}

	@Test
	void testTemplateWithNoDefaultDestination() {
		JmsTemplate jmsTemplate = new JmsTemplate();
		assertThrows(IllegalArgumentException.class, () -> new JmsItemWriter<>(jmsTemplate));
	}

}
