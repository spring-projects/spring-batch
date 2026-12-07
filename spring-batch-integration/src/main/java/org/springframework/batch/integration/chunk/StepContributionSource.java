/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.integration.chunk;

import java.util.Collection;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;

/**
 * A source of {@link StepContribution} instances that can be aggregated and used to
 * update an ongoing {@link StepExecution}.
 *
 * @author Dave Syer
 *
 */
public interface StepContributionSource {

	/**
	 * Get the currently available contributions and drain the source. The next call would
	 * return an empty collection, unless new contributions have arrived.
	 * @return a collection of {@link StepContribution} instances
	 */
	Collection<StepContribution> getStepContributions();

}
