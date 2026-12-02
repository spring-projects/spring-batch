/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.core.job.flow;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.batch.core.job.Job;

import org.jspecify.annotations.Nullable;
import org.springframework.aop.scope.ScopedObject;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.step.ListableStepLocator;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.AbstractJob;
import org.springframework.batch.core.job.SimpleStepHandler;
import org.springframework.batch.core.step.StepHolder;

/**
 * Implementation of the {@link Job} interface that allows for complex flows of steps,
 * rather than requiring sequential execution. In general, this job implementation was
 * designed to be used behind a parser, allowing for a namespace to abstract away details.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 * @since 2.0
 */
public class FlowJob extends AbstractJob {

	protected Flow flow;

	private final Map<String, Step> stepMap = new ConcurrentHashMap<>();

	private volatile boolean initialized = false;

	private volatile boolean duplicateStepNamesChecked = false;

	/**
	 * Create a {@link FlowJob} with null name and no flow (invalid state).
	 * @deprecated since 6.0 for removal in 7.0. Use {@link #FlowJob(String)} instead.
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	public FlowJob() {
		this(null);
	}

	/**
	 * Create a {@link FlowJob} with provided name and no flow (invalid state).
	 * @param name the name to be associated with the FlowJob.
	 */
	public FlowJob(String name) {
		super(name);
	}

	/**
	 * Check the step names of the flow for duplicates, unless the flow has scoped steps.
	 * @see AbstractJob#afterPropertiesSet()
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		super.afterPropertiesSet();
		// the job builders call this method, and so does the container for a job bean
		if (!this.duplicateStepNamesChecked) {
			this.duplicateStepNamesChecked = true;
			DuplicateStepNamesChecker.check(getName(), this.flow);
		}
	}

	/**
	 * Public setter for the flow.
	 * @param flow the flow to set
	 */
	public void setFlow(Flow flow) {
		this.flow = flow;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public @Nullable Step getStep(String stepName) {
		if (!initialized) {
			init();
		}
		return stepMap.get(stepName);
	}

	/**
	 * Initialize the step names
	 */
	private void init() {
		findSteps(flow, stepMap);
		initialized = true;
	}

	private void findSteps(Flow flow, Map<String, Step> map) {
		for (State state : flow.getStates()) {
			if (state instanceof ListableStepLocator locator) {
				for (String name : locator.getStepNames()) {
					map.put(name, locator.getStep(name));
				}
			}
			else if (state instanceof StepHolder stepHolder) {
				Step step = stepHolder.getStep();
				map.put(step.getName(), step);
			}
			else if (state instanceof FlowHolder flowHolder) {
				for (Flow subflow : flowHolder.getFlows()) {
					findSteps(subflow, map);
				}
			}
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Collection<String> getStepNames() {
		if (!initialized) {
			init();
		}
		return stepMap.keySet();
	}

	/**
	 * @see AbstractJob#doExecute(JobExecution)
	 */
	@Override
	protected void doExecute(JobExecution execution) throws JobExecutionException {
		try {
			JobFlowExecutor executor = new JobFlowExecutor(getJobRepository(),
					new SimpleStepHandler(getJobRepository()), execution);
			executor.updateJobExecutionStatus(flow.start(executor).getStatus());
		}
		catch (FlowExecutionException e) {
			if (e.getCause() instanceof JobExecutionException) {
				throw (JobExecutionException) e.getCause();
			}
			throw new JobExecutionException("Flow execution ended unexpectedly", e);
		}
	}

	/**
	 * Warns about distinct steps sharing the same name in a flow (including nested
	 * flows), as restart relies on step names. The check is skipped when the flow has
	 * scoped steps: getting their name would create them before the flow reaches them,
	 * before the attributes bound late to them are available.
	 */
	static final class DuplicateStepNamesChecker {

		static void check(String jobName, Flow flow) {
			// the check only produces a warning and must not fail the creation of the job
			try {
				if (hasScopedSteps(flow)) {
					logger.debug("Step names of job [" + jobName
							+ "] are not checked for duplicates, as the job has scoped steps."
							+ " Make sure steps have unique names, as restart relies on them.");
					return;
				}
				for (String name : findDuplicateStepNames(flow)) {
					logger.warn("Step name [" + name + "] is used by more than one step in job [" + jobName
							+ "]. Step names should be unique within a job: restart relies on them.");
				}
			}
			catch (RuntimeException e) {
				logger.debug("Could not check the step names of job [" + jobName + "] for duplicates", e);
			}
		}

		/**
		 * Find the names shared by distinct steps of the flow (including nested flows).
		 * The same step instance used several times in the flow is not considered a
		 * duplicate.
		 * @param flow the flow to check
		 * @return the duplicate step names, empty if all step names are unique
		 */
		static Set<String> findDuplicateStepNames(Flow flow) {
			Map<String, Step> steps = new HashMap<>();
			Set<String> duplicates = new LinkedHashSet<>();
			Deque<Flow> flows = new ArrayDeque<>(List.of(flow));
			while (!flows.isEmpty()) {
				for (State state : flows.pop().getStates()) {
					if (state instanceof ListableStepLocator locator) {
						for (String name : locator.getStepNames()) {
							Step step = locator.getStep(name);
							Step previous = steps.put(name, step);
							// the same step can appear several times
							if (previous != null && previous != step) {
								duplicates.add(name);
							}
						}
					}
					else if (state instanceof FlowHolder flowHolder) {
						flows.addAll(flowHolder.getFlows());
					}
				}
			}
			return duplicates;
		}

		private static boolean hasScopedSteps(Flow flow) {
			Deque<Flow> flows = new ArrayDeque<>(List.of(flow));
			while (!flows.isEmpty()) {
				for (State state : flows.pop().getStates()) {
					if (state instanceof StepHolder stepHolder && stepHolder.getStep() instanceof ScopedObject) {
						return true;
					}
					if (state instanceof FlowHolder flowHolder) {
						flows.addAll(flowHolder.getFlows());
					}
				}
			}
			return false;
		}

	}

}
