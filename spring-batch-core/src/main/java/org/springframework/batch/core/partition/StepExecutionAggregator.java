/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition;

import java.util.Collection;

import org.springframework.batch.core.step.StepExecution;

/**
 * Strategy for aggregating step executions, usually when they are the result of
 * partitioned or remote execution.
 *
 * @author Dave Syer
 * @author Taeik Lim
 * @author Mahmoud Ben Hassine
 * @since 2.1
 *
 */
@FunctionalInterface
public interface StepExecutionAggregator {

	/**
	 * Take the inputs and aggregate, putting the aggregates into the result.
	 * @param result the result to overwrite
	 * @param executions the inputs
	 */
	void aggregate(StepExecution result, Collection<StepExecution> executions);

}