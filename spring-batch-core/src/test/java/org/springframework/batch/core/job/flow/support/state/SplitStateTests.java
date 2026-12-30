/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.FlowExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.support.JobFlowExecutorSupport;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

/**
 * @author Dave Syer
 * @author Will Schipp
 *
 */
class SplitStateTests {

	private final JobFlowExecutorSupport executor = new JobFlowExecutorSupport();

	@Test
	void testBasicHandling() throws Exception {

		Collection<Flow> flows = new ArrayList<>();
		Flow flow1 = mock();
		Flow flow2 = mock();
		flows.add(flow1);
		flows.add(flow2);

		SplitState state = new SplitState(flows, "foo");

		when(flow1.start(executor)).thenReturn(new FlowExecution("step1", FlowExecutionStatus.COMPLETED));
		when(flow2.start(executor)).thenReturn(new FlowExecution("step1", FlowExecutionStatus.COMPLETED));

		FlowExecutionStatus result = state.handle(executor);
		assertEquals(FlowExecutionStatus.COMPLETED, result);

	}

	@Test
	void testConcurrentHandling() throws Exception {

		Flow flow1 = mock();
		Flow flow2 = mock();

		SplitState state = new SplitState(Arrays.asList(flow1, flow2), "foo");
		state.setTaskExecutor(new SimpleAsyncTaskExecutor());

		when(flow1.start(executor)).thenReturn(new FlowExecution("step1", FlowExecutionStatus.COMPLETED));
		when(flow2.start(executor)).thenReturn(new FlowExecution("step1", FlowExecutionStatus.COMPLETED));
		FlowExecutionStatus result = state.handle(executor);
		assertEquals(FlowExecutionStatus.COMPLETED, result);

	}

}
