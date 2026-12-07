/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms.builder;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.jms.JmsItemWriter;
import org.springframework.batch.infrastructure.item.jms.builder.JmsItemWriterBuilder;
import org.springframework.jms.core.JmsOperations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
class JmsItemWriterBuilderTests {

	@Test
	void testNoItem() throws Exception {
		JmsOperations jmsTemplate = mock();
		JmsItemWriter<String> itemWriter = new JmsItemWriterBuilder<String>().jmsTemplate(jmsTemplate).build();
		ArgumentCaptor<String> argCaptor = ArgumentCaptor.forClass(String.class);
		itemWriter.write(Chunk.of("foo", "bar"));
		verify(jmsTemplate, times(2)).convertAndSend(argCaptor.capture());
		assertEquals("foo", argCaptor.getAllValues().get(0), "Expected foo");
		assertEquals("bar", argCaptor.getAllValues().get(1), "Expected bar");
	}

	@Test
	void testNullJmsTemplate() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new JmsItemWriterBuilder<String>().build());
		assertEquals("jmsTemplate is required.", exception.getMessage());
	}

}
