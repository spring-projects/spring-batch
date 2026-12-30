/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

import org.jspecify.annotations.Nullable;

/**
 * Exception representing any errors encountered while processing a stream.
 *
 * @author Dave Syer
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 */
public class ItemStreamException extends RuntimeException {

	/**
	 * @param message the String that contains a detailed message.
	 */
	public ItemStreamException(String message) {
		super(message);
	}

	/**
	 * Constructs a new instance with a message and nested exception.
	 * @param msg the exception message (can be {@code null}).
	 * @param nested the cause of the exception.
	 */
	public ItemStreamException(@Nullable String msg, Throwable nested) {
		super(msg, nested);
	}

	/**
	 * Constructs a new instance with a nested exception and empty message.
	 * @param nested the cause of the exception.
	 */
	public ItemStreamException(Throwable nested) {
		super(nested);
	}

}
