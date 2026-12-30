/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.mail;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.batch.infrastructure.item.mail.MailErrorHandler;
import org.springframework.mail.MailMessage;

/**
 * This handler prints out failed messages with their exceptions. It also maintains a list
 * of all failed messages it receives for lookup later by an assertion.
 *
 * @author Dan Garrette
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 */
public class TestMailErrorHandler implements MailErrorHandler {

	private static final Log LOGGER = LogFactory.getLog(TestMailErrorHandler.class);

	private final List<MailMessage> failedMessages = new ArrayList<>();

	@Override
	public void handle(MailMessage failedMessage, Exception ex) {
		this.failedMessages.add(failedMessage);
		LOGGER.error("Mail message failed: " + failedMessage, ex);
	}

	public List<MailMessage> getFailedMessages() {
		return failedMessages;
	}

	public void clear() {
		this.failedMessages.clear();
	}

}
