/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.jms;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.jms.JmsMethodInvocationRecoverer;
import org.springframework.jms.core.JmsOperations;

/**
 * @author Dave Syer
 * @author Will Schipp
 *
 */
class JmsMethodInvocationRecovererTests {

	@Test
	void testRecoverWithNoDestination() {
		JmsOperations jmsTemplate = mock();
		JmsMethodInvocationRecoverer<String> itemReader = new JmsMethodInvocationRecoverer<>(jmsTemplate);
		jmsTemplate.convertAndSend("foo");

		itemReader.setJmsTemplate(jmsTemplate);
		itemReader.recover(new Object[] { "foo" }, null);

	}

}
