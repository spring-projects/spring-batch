/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

/**
 * Exception indicating that an {@link ItemReader} needed to be opened before read.
 *
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class ReaderNotOpenException extends ItemReaderException {

	/**
	 * Create a new {@link ReaderNotOpenException} based on a message.
	 * @param message the message for this exception
	 */
	public ReaderNotOpenException(String message) {
		super(message);
	}

	/**
	 * Create a new {@link ReaderNotOpenException} based on a message and another
	 * exception.
	 * @param msg the message for this exception
	 * @param nested the other exception
	 */
	public ReaderNotOpenException(String msg, Throwable nested) {
		super(msg, nested);
	}

}
