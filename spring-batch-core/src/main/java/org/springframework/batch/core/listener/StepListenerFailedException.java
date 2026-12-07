/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

/**
 * Exception to indicate a problem in a step listener.
 *
 * @author Dave Syer
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0 with no replacement. Scheduled for removal in 6.2.
 */
// The deprecation is based on the fact that a step listeners are not designed to throw
// exceptions
@Deprecated(since = "6.0", forRemoval = true)
public class StepListenerFailedException extends RuntimeException {

	/**
	 * @param message describes the error to the user
	 * @param t the exception that was thrown by a listener
	 */
	public StepListenerFailedException(String message, Throwable t) {
		super(message, t);
	}

}
