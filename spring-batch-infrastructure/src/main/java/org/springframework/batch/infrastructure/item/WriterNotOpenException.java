/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

/**
 * Exception indicating that an {@link ItemWriter} needed to be opened before being
 * written to.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 */
public class WriterNotOpenException extends ItemWriterException {

	/**
	 * Create a new {@link WriterNotOpenException} based on a message.
	 * @param message the message for this exception
	 */
	public WriterNotOpenException(String message) {
		super(message);
	}

	/**
	 * Create a new {@link WriterNotOpenException} based on a message and another
	 * exception.
	 * @param msg the message for this exception
	 * @param nested the other exception
	 */
	public WriterNotOpenException(String msg, Throwable nested) {
		super(msg, nested);
	}

}
