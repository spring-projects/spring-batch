/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

/**
 * A base exception class that all exceptions thrown from an {@link ItemReader} extend.
 *
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public abstract class ItemReaderException extends RuntimeException {

	/**
	 * Create a new {@link ItemReaderException} based on a message and another exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public ItemReaderException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Create a new {@link ItemReaderException} based on a message.
	 * @param message the message for this exception
	 */
	public ItemReaderException(String message) {
		super(message);
	}

}
