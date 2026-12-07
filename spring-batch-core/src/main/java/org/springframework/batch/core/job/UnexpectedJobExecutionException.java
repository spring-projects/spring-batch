/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.job;

/**
 * Indicates to the framework that a critical error has occurred and processing should
 * immediately stop.
 *
 * @author Lucas Ward
 *
 */
public class UnexpectedJobExecutionException extends RuntimeException {

	private static final long serialVersionUID = 8838982304219248527L;

	/**
	 * Constructs a new instance with a message.
	 * @param msg The exception message.
	 *
	 */
	public UnexpectedJobExecutionException(String msg) {
		super(msg);
	}

	/**
	 * Constructs a new instance with a message.
	 * @param msg The exception message.
	 * @param nested An instance of {@link Throwable} that is the cause of the exception.
	 *
	 */
	public UnexpectedJobExecutionException(String msg, Throwable nested) {
		super(msg, nested);
	}

}
