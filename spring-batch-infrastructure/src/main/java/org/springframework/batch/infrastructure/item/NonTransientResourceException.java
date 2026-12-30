/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

/**
 * Exception indicating that an error has been encountered doing I/O from a reader, and
 * the exception should be considered fatal.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class NonTransientResourceException extends ItemReaderException {

	/**
	 * Create a new {@link NonTransientResourceException} based on a message and another
	 * exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public NonTransientResourceException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Create a new {@link NonTransientResourceException} based on a message.
	 * @param message the message for this exception
	 */
	public NonTransientResourceException(String message) {
		super(message);
	}

}
