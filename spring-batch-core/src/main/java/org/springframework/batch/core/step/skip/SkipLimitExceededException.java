/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

import org.springframework.batch.core.step.Step;

/**
 * Exception indicating that the skip limit for a particular {@link Step} has been
 * exceeded.
 *
 * @author Ben Hale
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class SkipLimitExceededException extends SkipException {

	private final long skipLimit;

	public SkipLimitExceededException(long skipLimit, Throwable t) {
		super("Skip limit of '" + skipLimit + "' exceeded", t);
		this.skipLimit = skipLimit;
	}

	public long getSkipLimit() {
		return skipLimit;
	}

}
