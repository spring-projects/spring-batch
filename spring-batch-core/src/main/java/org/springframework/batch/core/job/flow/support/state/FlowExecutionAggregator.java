/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support.state;

import java.util.Collection;

import org.springframework.batch.core.job.flow.FlowExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;

/**
 * Strategy interface for aggregating {@link FlowExecution} instances into a single exit
 * status.
 *
 * @author Dave Syer
 * @since 2.0
 */
public interface FlowExecutionAggregator {

	/**
	 * @param executions the executions to aggregate
	 * @return a summary status for the whole lot
	 */
	FlowExecutionStatus aggregate(Collection<FlowExecution> executions);

}
