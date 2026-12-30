/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.mail;

import org.springframework.mail.MailException;
import org.springframework.mail.MailMessage;
import org.springframework.mail.MailSendException;

/**
 * This {@link MailErrorHandler} implementation simply rethrows the exception it receives.
 *
 * @author Dan Garrette
 * @author Dave Syer
 * @since 2.1
 */
public class DefaultMailErrorHandler implements MailErrorHandler {

	private static final int DEFAULT_MAX_MESSAGE_LENGTH = 1024;

	private int maxMessageLength = DEFAULT_MAX_MESSAGE_LENGTH;

	/**
	 * The limit for the size of message that will be copied to the exception message.
	 * Output will be truncated beyond that. Default value is 1024.
	 * @param maxMessageLength the maximum message length
	 */
	public void setMaxMessageLength(int maxMessageLength) {
		this.maxMessageLength = maxMessageLength;
	}

	/**
	 * Wraps the input exception with a runtime {@link MailException}. The exception
	 * message will contain the failed message (using toString).
	 * @param message a failed message
	 * @param exception a MessagingException
	 * @throws MailException a translation of the Exception
	 * @see MailErrorHandler#handle(MailMessage, Exception)
	 */
	@Override
	public void handle(MailMessage message, Exception exception) throws MailException {
		String msg = message.toString();
		throw new MailSendException(
				"Mail server send failed: " + msg.substring(0, Math.min(maxMessageLength, msg.length())), exception);
	}

}
