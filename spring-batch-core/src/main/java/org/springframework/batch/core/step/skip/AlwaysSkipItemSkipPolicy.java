/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

/**
 * Implementation of the {@link SkipPolicy} interface that will always return that an item
 * should be skipped.
 *
 * @author Ben Hale
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 */
public class AlwaysSkipItemSkipPolicy implements SkipPolicy {

	@Override
	public boolean shouldSkip(Throwable t, long skipCount) {
		return true;
	}

}
