/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

/**
 * This exception should be thrown when there are validation errors.
 *
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class ValidationException extends RuntimeException {

	/**
	 * Create a new {@link ValidationException} based on a message and another exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public ValidationException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Create a new {@link ValidationException} based on a message.
	 * @param message the message for this exception
	 */
	public ValidationException(String message) {
		super(message);
	}

}
