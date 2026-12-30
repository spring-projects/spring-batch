/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

/**
 * Used to signal an unexpected end of an input or message stream. This is an abnormal
 * condition, not just the end of the data - e.g. if a resource becomes unavailable, or a
 * stream becomes unreadable.
 *
 * @author Dave Syer
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class UnexpectedInputException extends ItemReaderException {

	/**
	 * Create a new {@link UnexpectedInputException} based on a message.
	 * @param message the message for this exception
	 */
	public UnexpectedInputException(String message) {
		super(message);
	}

	/**
	 * Create a new {@link UnexpectedInputException} based on a message and another
	 * exception.
	 * @param msg the message for this exception
	 * @param nested the other exception
	 */
	public UnexpectedInputException(String msg, Throwable nested) {
		super(msg, nested);
	}

}
