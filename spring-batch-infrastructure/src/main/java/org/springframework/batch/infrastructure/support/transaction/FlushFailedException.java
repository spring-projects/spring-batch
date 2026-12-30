/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support.transaction;

/**
 * Unchecked exception indicating that an error has occurred while trying to flush a
 * buffer.
 *
 * @author Lucas Ward
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class FlushFailedException extends RuntimeException {

	/**
	 * Create a new {@link FlushFailedException} based on a message and another exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public FlushFailedException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Create a new {@link FlushFailedException} based on a message.
	 * @param message the message for this exception
	 */
	public FlushFailedException(String message) {
		super(message);
	}

}
