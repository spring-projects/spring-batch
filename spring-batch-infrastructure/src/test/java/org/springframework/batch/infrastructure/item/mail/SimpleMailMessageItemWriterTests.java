/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.mail;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.mail.MessagingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.mail.SimpleMailMessageItemWriter;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.util.ReflectionUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Dave Syer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 * @since 2.1
 *
 */
class SimpleMailMessageItemWriterTests {

	private final MailSender mailSender = mock();

	private final SimpleMailMessageItemWriter writer = new SimpleMailMessageItemWriter(mailSender);

	@BeforeEach
	void setUp() {
		writer.setMailSender(mailSender);
	}

	@Test
	void testSend() {

		SimpleMailMessage foo = new SimpleMailMessage();
		SimpleMailMessage bar = new SimpleMailMessage();
		SimpleMailMessage[] items = new SimpleMailMessage[] { foo, bar };

		writer.write(Chunk.of(items));

		// Spring 4.1 changed the send method to be vargs instead of an array
		if (ReflectionUtils.findMethod(SimpleMailMessage.class, "send", SimpleMailMessage[].class) != null) {
			verify(mailSender).send(aryEq(items));
		}
		else {
			verify(mailSender).send(items);
		}
	}

	@Test
	void testDefaultErrorHandler() {

		SimpleMailMessage foo = new SimpleMailMessage();
		SimpleMailMessage bar = new SimpleMailMessage();
		SimpleMailMessage[] items = new SimpleMailMessage[] { foo, bar };

		// Spring 4.1 changed the send method to be vargs instead of an array
		if (ReflectionUtils.findMethod(SimpleMailMessage.class, "send", SimpleMailMessage[].class) != null) {
			mailSender.send(aryEq(items));
		}
		else {
			mailSender.send(items);
		}

		when(mailSender).thenThrow(new MailSendException(
				Collections.singletonMap((Object) foo, (Exception) new MessagingException("FOO"))));

		assertThrows(MailSendException.class, () -> writer.write(Chunk.of(items)));
	}

	@Test
	void testCustomErrorHandler() {

		final AtomicReference<String> content = new AtomicReference<>();
		writer.setMailErrorHandler((message, exception) -> content.set(exception.getMessage()));

		SimpleMailMessage foo = new SimpleMailMessage();
		SimpleMailMessage bar = new SimpleMailMessage();
		SimpleMailMessage[] items = new SimpleMailMessage[] { foo, bar };

		// Spring 4.1 changed the send method to be vargs instead of an array
		if (ReflectionUtils.findMethod(SimpleMailMessage.class, "send", SimpleMailMessage[].class) != null) {
			mailSender.send(aryEq(items));
		}
		else {
			mailSender.send(items);
		}

		when(mailSender).thenThrow(new MailSendException(
				Collections.singletonMap((Object) foo, (Exception) new MessagingException("FOO"))));

		writer.write(Chunk.of(items));

		assertEquals("FOO", content.get());
	}

}
