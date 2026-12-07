/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

/**
 * Policy for determining whether or not some processing should be skipped.
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 */
@FunctionalInterface
public interface SkipPolicy {

	/**
	 * Returns true or false, indicating whether or not processing should continue with
	 * the given throwable. Clients may use {@code skipCount < 0} to probe for exception
	 * types that are skippable, so implementations should be able to handle gracefully
	 * the case where {@code skipCount < 0}. Implementations should avoid throwing any
	 * undeclared exceptions.
	 * @param t exception encountered while processing
	 * @param skipCount currently running count of skips
	 * @return true if processing should continue, false otherwise.
	 * @throws SkipLimitExceededException if a limit is breached
	 * @throws IllegalArgumentException if the exception is null
	 */
	boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException;

}
