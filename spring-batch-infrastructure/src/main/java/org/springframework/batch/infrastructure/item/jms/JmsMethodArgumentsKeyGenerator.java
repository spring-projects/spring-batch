/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.springframework.batch.infrastructure.item.UnexpectedInputException;
import org.springframework.retry.interceptor.MethodArgumentsKeyGenerator;

/**
 * A {@link MethodArgumentsKeyGenerator} for JMS
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JmsMethodArgumentsKeyGenerator implements MethodArgumentsKeyGenerator {

	/**
	 * If the message is a {@link Message} then returns the JMS message ID. Otherwise just
	 * return the first argument.
	 *
	 * @see org.springframework.retry.interceptor.MethodArgumentsKeyGenerator#getKey(Object[])
	 * @throws UnexpectedInputException if the JMS id cannot be determined from a JMS
	 * Message
	 * @throws IllegalArgumentException if the arguments are empty
	 */
	@Override
	public Object getKey(Object[] items) {
		for (Object item : items) {
			if (item instanceof Message message) {
				try {
					return message.getJMSMessageID();
				}
				catch (JMSException e) {
					throw new UnexpectedInputException("Could not extract message ID", e);
				}
			}
		}
		if (items.length == 0) {
			throw new IllegalArgumentException(
					"Method parameters are empty.  The key generator cannot determine a unique key.");
		}
		return items[0];
	}

}
