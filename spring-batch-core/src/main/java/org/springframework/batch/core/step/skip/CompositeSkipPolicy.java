/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeSkipPolicy implements SkipPolicy {

	private SkipPolicy[] skipPolicies;

	public CompositeSkipPolicy() {
		this(new SkipPolicy[0]);
	}

	public CompositeSkipPolicy(SkipPolicy[] skipPolicies) {
		this.skipPolicies = skipPolicies;
	}

	public void setSkipPolicies(SkipPolicy[] skipPolicies) {
		this.skipPolicies = skipPolicies;
	}

	@Override
	public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
		for (SkipPolicy policy : skipPolicies) {
			if (policy.shouldSkip(t, skipCount)) {
				return true;
			}
		}
		return false;
	}

}
