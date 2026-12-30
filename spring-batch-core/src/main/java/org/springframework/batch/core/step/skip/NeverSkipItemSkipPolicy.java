/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

/**
 * {@link SkipPolicy} implementation that always returns false, indicating that an item
 * should not be skipped.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 */
public class NeverSkipItemSkipPolicy implements SkipPolicy {

	@Override
	public boolean shouldSkip(Throwable t, long skipCount) {
		return false;
	}

}
