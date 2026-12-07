/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

import org.springframework.batch.core.job.UnexpectedJobExecutionException;

/**
 * Special exception to indicate a failure in a skip policy. These need special treatment
 * in the framework in case a skip sends itself into an infinite loop.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0 with no replacement. Scheduled for removal in 6.2.
 */
// The deprecation is based on the fact that a SkipPolicy is not designed to throw
// exceptions other than SkipLimitExceededException
@Deprecated(since = "6.0", forRemoval = true)
public class SkipPolicyFailedException extends UnexpectedJobExecutionException {

	/**
	 * @param message describes the error to the user
	 * @param ex the exception that was thrown by a {@link SkipPolicy}
	 * @param t the exception that caused the skip
	 */
	public SkipPolicyFailedException(String message, RuntimeException ex, Throwable t) {
		super(message + "\n" + t.getClass().getName() + ": " + t.getMessage(), ex);
	}

}
