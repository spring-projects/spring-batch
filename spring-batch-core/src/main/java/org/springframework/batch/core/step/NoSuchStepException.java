/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

/**
 * Exception to signal that a step was requested that is unknown or does not exist.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class NoSuchStepException extends Exception {

	/**
	 * Create a new exception instance with the message provided.
	 * @param message the message to be used for this exception.
	 */
	public NoSuchStepException(String message) {
		super(message);
	}

}
