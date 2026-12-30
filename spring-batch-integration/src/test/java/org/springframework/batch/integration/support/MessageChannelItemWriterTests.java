/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.support;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.integration.core.MessagingTemplate;
import org.springframework.messaging.MessageChannel;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link MessageChannelItemWriter}.
 *
 * @author Mahmoud Ben Hassine
 */
class MessageChannelItemWriterTests {

	@Test
	void testWrite() throws Exception {
		// given
		MessageChannel messageChannel = mock();
		MessagingTemplate messagingTemplate = mock();
		MessageChannelItemWriter<String> itemWriter = new MessageChannelItemWriter<>(messagingTemplate, messageChannel);
		Chunk<String> items = Chunk.of("foo", "bar");

		// when
		itemWriter.write(items);

		// then
		Mockito.verify(messagingTemplate, Mockito.times(2)).send(eq(messageChannel), Mockito.any());
	}

}