/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.mail;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.mail.MessagingException;

import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

/**
 * @author Dan Garrette
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 */
public class TestMailSender implements MailSender {

	private List<String> subjectsToFail = new ArrayList<>();

	private final List<SimpleMailMessage> received = new ArrayList<>();

	public void clear() {
		received.clear();
	}

	@Override
	public void send(SimpleMailMessage simpleMessage) throws MailException {
		throw new UnsupportedOperationException("Not implemented.  Use send(SimpleMailMessage[]).");
	}

	public void setSubjectsToFail(List<String> subjectsToFail) {
		this.subjectsToFail = subjectsToFail;
	}

	@Override
	public void send(SimpleMailMessage... simpleMessages) throws MailException {
		Map<Object, Exception> failedMessages = new LinkedHashMap<>();
		for (SimpleMailMessage simpleMessage : simpleMessages) {
			if (subjectsToFail.contains(simpleMessage.getSubject())) {
				failedMessages.put(simpleMessage, new MessagingException());
			}
			else {
				received.add(simpleMessage);
			}
		}
		if (!failedMessages.isEmpty()) {
			throw new MailSendException(failedMessages);
		}
	}

	public List<SimpleMailMessage> getReceivedMessages() {
		return received;
	}

}
