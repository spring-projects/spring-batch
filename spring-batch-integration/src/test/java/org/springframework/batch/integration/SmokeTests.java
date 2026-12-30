/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.PollableChannel;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig
class SmokeTests {

	@Autowired
	private MessageChannel smokein;

	@Autowired
	private PollableChannel smokeout;

	@Test
	void testDummyWithSimpleAssert() {
		assertTrue(true);
	}

	@Test
	void testVanillaSendAndReceive() {
		smokein.send(new GenericMessage<>("foo"));
		@SuppressWarnings("unchecked")
		Message<String> message = (Message<String>) smokeout.receive(100);
		String result = message == null ? null : message.getPayload();
		assertEquals("foo: 1", result);
		assertEquals(1, AnnotatedEndpoint.count);
	}

	@MessageEndpoint
	static class AnnotatedEndpoint {

		// This has to be static because Spring Integration registers the handler
		// more than once (every time a test instance is created), but only one of
		// them will get the message.
		private volatile static int count = 0;

		@ServiceActivator(inputChannel = "smokein", outputChannel = "smokeout")
		public String process(String message) {
			count++;
			String result = message + ": " + count;
			return result;
		}

	}

}
