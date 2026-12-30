/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.flow.FlowExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;

/**
 * @author Dave Syer
 *
 */
class SimpleFlowExecutionAggregatorTests {

	private final MaxValueFlowExecutionAggregator aggregator = new MaxValueFlowExecutionAggregator();

	@Test
	void testFailed() {
		FlowExecution first = new FlowExecution("foo", FlowExecutionStatus.COMPLETED);
		FlowExecution second = new FlowExecution("foo", FlowExecutionStatus.FAILED);
		assertTrue(first.compareTo(second) < 0, "Should be negative");
		assertTrue(second.compareTo(first) > 0, "Should be positive");
		assertEquals(FlowExecutionStatus.FAILED, aggregator.aggregate(Arrays.asList(first, second)));
	}

	@Test
	void testEmpty() {
		assertEquals(FlowExecutionStatus.UNKNOWN, aggregator.aggregate(Collections.<FlowExecution>emptySet()));
	}

}
