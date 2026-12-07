/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.jms;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.jms.Message;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.jms.JmsNewMethodArgumentsIdentifier;

/**
 * @author Dave Syer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 *
 */
class JmsNewMethodArgumentsIdentifierTests {

	private final JmsNewMethodArgumentsIdentifier<String> newMethodArgumentsIdentifier = new JmsNewMethodArgumentsIdentifier<>();

	@Test
	void testIsNewForMessage() throws Exception {
		Message message = mock();
		when(message.getJMSRedelivered()).thenReturn(true);
		assertFalse(newMethodArgumentsIdentifier.isNew(new Object[] { message }));

	}

	@Test
	void testIsNewForNonMessage() {
		assertFalse(newMethodArgumentsIdentifier.isNew(new Object[] { "foo" }));
	}

}
