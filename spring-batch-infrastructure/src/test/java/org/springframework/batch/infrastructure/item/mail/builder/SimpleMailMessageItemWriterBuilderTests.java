/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.mail.builder;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.mail.MessagingException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.mail.SimpleMailMessageItemWriter;
import org.springframework.batch.infrastructure.item.mail.builder.SimpleMailMessageItemWriterBuilder;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
class SimpleMailMessageItemWriterBuilderTests {

	private MailSender mailSender;

	private SimpleMailMessage foo;

	private SimpleMailMessage bar;

	private SimpleMailMessage[] items;

	@BeforeEach
	void setup() {
		mailSender = mock();
		this.foo = new SimpleMailMessage();
		this.bar = new SimpleMailMessage();
		this.items = new SimpleMailMessage[] { this.foo, this.bar };
	}

	@Test
	void testSend() {
		SimpleMailMessageItemWriter writer = new SimpleMailMessageItemWriterBuilder().mailSender(this.mailSender)
			.build();

		writer.write(Chunk.of(this.items));
		verify(this.mailSender).send(this.foo, this.bar);
	}

	@Test
	void testMailSenderNotSet() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new SimpleMailMessageItemWriterBuilder().build());
		assertEquals("A mailSender is required", exception.getMessage());
	}

	@Test
	void testErrorHandler() {
		SimpleMailMessageItemWriter writer = new SimpleMailMessageItemWriterBuilder().mailSender(this.mailSender)
			.build();

		this.mailSender.send(this.foo, this.bar);
		when(this.mailSender)
			.thenThrow(new MailSendException(Collections.singletonMap(this.foo, new MessagingException("FOO"))));
		assertThrows(MailSendException.class, () -> writer.write(Chunk.of(this.items)));
	}

	@Test
	void testCustomErrorHandler() {
		final AtomicReference<String> content = new AtomicReference<>();
		SimpleMailMessageItemWriter writer = new SimpleMailMessageItemWriterBuilder()
			.mailErrorHandler((message, exception) -> content.set(exception.getMessage()))
			.mailSender(this.mailSender)
			.build();

		this.mailSender.send(this.foo, this.bar);
		when(this.mailSender)
			.thenThrow(new MailSendException(Collections.singletonMap(this.foo, new MessagingException("FOO"))));
		writer.write(Chunk.of(this.items));
		assertEquals("FOO", content.get());
	}

}
