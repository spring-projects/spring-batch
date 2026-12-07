/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.mail;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.mail.MessagingException;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.mail.DefaultMailErrorHandler;
import org.springframework.mail.MailException;
import org.springframework.mail.MailMessage;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 *
 */
class DefaultMailErrorHandlerTests {

	private final DefaultMailErrorHandler handler = new DefaultMailErrorHandler();

	/**
	 * Test method for {@link DefaultMailErrorHandler#setMaxMessageLength(int)}.
	 */
	@Test
	void testSetMaxMessageLength() {
		handler.setMaxMessageLength(20);
		SimpleMailMessage mailMessage = new SimpleMailMessage();
		Exception exception = assertThrows(MailException.class,
				() -> handler.handle(mailMessage, new MessagingException()));
		String message = exception.getMessage();
		assertTrue(message.matches(".*SimpleMailMessage: f.*"), "Wrong message: " + message);
	}

	/**
	 * Test method for {@link DefaultMailErrorHandler#handle(MailMessage, Exception)}.
	 */
	@Test
	void testHandle() {
		assertThrows(MailSendException.class, () -> handler.handle(new SimpleMailMessage(), new MessagingException()));
	}

}
