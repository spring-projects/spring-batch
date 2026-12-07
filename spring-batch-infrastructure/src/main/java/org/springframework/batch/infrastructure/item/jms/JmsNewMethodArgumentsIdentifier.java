/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms;

import jakarta.jms.JMSException;
import jakarta.jms.Message;

import org.springframework.batch.infrastructure.item.UnexpectedInputException;
import org.springframework.retry.interceptor.NewMethodArgumentsIdentifier;

/**
 * A {@link NewMethodArgumentsIdentifier} for JMS that looks for a message in the
 * arguments and checks its delivery status.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JmsNewMethodArgumentsIdentifier<T> implements NewMethodArgumentsIdentifier {

	/**
	 * If any of the arguments is a message, check the JMS re-delivered flag and return
	 * it, otherwise return false to be on the safe side.
	 *
	 * @see org.springframework.retry.interceptor.NewMethodArgumentsIdentifier#isNew(java.lang.Object[])
	 */
	@Override
	public boolean isNew(Object[] args) {

		for (Object item : args) {
			if (item instanceof Message message) {
				try {
					return !message.getJMSRedelivered();
				}
				catch (JMSException e) {
					throw new UnexpectedInputException("Could not extract message ID", e);
				}
			}
		}
		return false;
	}

}
