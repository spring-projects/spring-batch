/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

/**
 * Unchecked exception indicating that an error has occurred while trying to clear a
 * buffer on a rollback.
 *
 * @author Lucas Ward
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class WriteFailedException extends ItemWriterException {

	/**
	 * Create a new {@link WriteFailedException} based on a message and another exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public WriteFailedException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Create a new {@link WriteFailedException} based on a message.
	 * @param message the message for this exception
	 */
	public WriteFailedException(String message) {
		super(message);
	}

}
