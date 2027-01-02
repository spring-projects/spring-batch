/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.partition.support;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.partition.PartitionNameProvider;
import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.core.partition.StepExecutionSplitter;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.util.CollectionUtils;

/**
 * Generic implementation of {@link StepExecutionSplitter} that delegates to a
 * {@link Partitioner} to generate {@link ExecutionContext} instances. Takes care of
 * restartability and identifying the step executions from previous runs of the same job.
 * The generated {@link StepExecution} instances have names that identify them uniquely in
 * the partition. The name is constructed from a base (name of the target step) plus a
 * suffix taken from the {@link Partitioner} identifiers, separated by a colon, e.g.
 * <code>{step1:partition0, step1:partition1, ...}</code>.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 * @since 2.0
 */
public class SimpleStepExecutionSplitter implements StepExecutionSplitter {

	private String stepName;

	private Partitioner partitioner;

	private boolean allowStartIfComplete = false;

	private JobRepository jobRepository;

	/**
	 * Construct a {@link SimpleStepExecutionSplitter} from its mandatory properties.
	 * @param jobRepository the {@link JobRepository}
	 * @param stepName the target step name
	 * @param partitioner a {@link Partitioner} to use for generating input parameters
	 */
	public SimpleStepExecutionSplitter(JobRepository jobRepository, String stepName, Partitioner partitioner) {
		this.jobRepository = jobRepository;
		this.partitioner = partitioner;
		this.stepName = stepName;
	}

	/**
	 * Flag to indicate that the partition target step is allowed to start if an execution
	 * is complete. Defaults to the same value as the underlying step. Set this manually
	 * to override the underlying step properties.
	 *
	 * @see Step#isAllowStartIfComplete()
	 * @param allowStartIfComplete the value to set
	 */
	public void setAllowStartIfComplete(boolean allowStartIfComplete) {
		this.allowStartIfComplete = allowStartIfComplete;
	}

	/**
	 * The job repository that will be used to manage the persistence of the delegate step
	 * executions.
	 * @param jobRepository the JobRepository to set
	 */
	public void setJobRepository(JobRepository jobRepository) {
		this.jobRepository = jobRepository;
	}

	/**
	 * The {@link Partitioner} that will be used to generate step execution meta data for
	 * the target step.
	 * @param partitioner the partitioner to set
	 */
	public void setPartitioner(Partitioner partitioner) {
		this.partitioner = partitioner;
	}

	/**
	 * The name of the target step that will be executed across the partitions. Mandatory
	 * with no default.
	 * @param stepName the step name to set
	 */
	public void setStepName(String stepName) {
		this.stepName = stepName;
	}

	/**
	 * @see StepExecutionSplitter#getStepName()
	 */
	@Override
	public String getStepName() {
		return this.stepName;
	}

	/**
	 * @see StepExecutionSplitter#split(StepExecution, int)
	 */
	@Override
	public Set<StepExecution> split(StepExecution stepExecution, int gridSize) throws JobExecutionException {

		JobExecution jobExecution = stepExecution.getJobExecution();

		Map<String, ExecutionContext> contexts = getContexts(stepExecution, gridSize);
		Set<StepExecution> set = CollectionUtils.newHashSet(contexts.size());

		for (Entry<String, ExecutionContext> context : contexts.entrySet()) {

			// Make the step execution name unique and repeatable
			String stepName = this.stepName + STEP_NAME_SEPARATOR + context.getKey();
			StepExecution lastStepExecution = jobRepository.getLastStepExecution(jobExecution.getJobInstance(),
					stepName);
			if (lastStepExecution == null) { // fresh start
				StepExecution currentStepExecution = jobRepository.createStepExecution(stepName, jobExecution,
						context.getValue());
				set.add(currentStepExecution);
			}
			else { // restart
				if (shouldStart(allowStartIfComplete, stepExecution, lastStepExecution)) {
					StepExecution currentStepExecution = jobRepository.createStepExecution(stepName, jobExecution,
							lastStepExecution.getExecutionContext());
					set.add(currentStepExecution);
				}
			}
		}

		Set<StepExecution> executions = CollectionUtils.newHashSet(set.size());
		executions.addAll(set);

		return executions;

	}

	private Map<String, ExecutionContext> getContexts(StepExecution stepExecution, int gridSize)
			throws JobExecutionException {

		ExecutionContext context = stepExecution.getExecutionContext();
		String key = SimpleStepExecutionSplitter.class.getSimpleName() + ".GRID_SIZE";

		// If this is a restart we must retain the same grid size, ignoring the
		// one passed in...
		boolean restart = context.containsKey(key);
		int splitSize = (int) context.getLong(key, gridSize);
		context.putLong(key, splitSize);
		if (context.isDirty()) {
			jobRepository.updateExecutionContext(stepExecution);
		}

		if (restart && partitioner instanceof PartitionNameProvider partitionNameProvider) {
			return getRestartContexts(stepExecution, partitionNameProvider, splitSize);
		}
		return partitioner.partition(splitSize);
	}

	private Map<String, ExecutionContext> getRestartContexts(StepExecution stepExecution,
			PartitionNameProvider partitionNameProvider, int splitSize) throws JobExecutionException {

		Set<String> recordedStepNames = getRecordedPartitionStepNames(stepExecution);
		if (recordedStepNames.isEmpty()) {
			return partitioner.partition(splitSize);
		}

		Map<String, ExecutionContext> result = new HashMap<>();
		List<String> unrecordedStepNames = new ArrayList<>();
		for (String name : partitionNameProvider.getPartitionNames(splitSize)) {
			String partitionStepName = this.stepName + STEP_NAME_SEPARATOR + name;
			if (!recordedStepNames.contains(partitionStepName)) {
				unrecordedStepNames.add(partitionStepName);
			}
			/*
			 * We need to return the same keys as the original (failed) execution, but the
			 * execution contexts will be discarded so they can be empty.
			 */
			result.put(name, new ExecutionContext());
		}
		if (!unrecordedStepNames.isEmpty()) {
			throw new JobExecutionException("Cannot restart partitioned step " + this.stepName
					+ ": no previous step execution found for partitions " + unrecordedStepNames);
		}
		return result;
	}

	private Set<String> getRecordedPartitionStepNames(StepExecution stepExecution) {
		String partitionStepNamePrefix = this.stepName + STEP_NAME_SEPARATOR;
		return jobRepository.getJobExecutions(stepExecution.getJobExecution().getJobInstance())
			.stream()
			.flatMap(jobExecution -> jobExecution.getStepExecutions().stream())
			.map(StepExecution::getStepName)
			.filter(name -> name.startsWith(partitionStepNamePrefix))
			.collect(Collectors.toSet());
	}

	private boolean shouldStart(boolean allowStartIfComplete, StepExecution stepExecution,
			StepExecution lastStepExecution) throws JobExecutionException {

		BatchStatus stepStatus = lastStepExecution.getStatus();

		if (stepStatus == BatchStatus.UNKNOWN) {
			throw new JobExecutionException("Cannot restart step from UNKNOWN status.  "
					+ "The last execution ended with a failure that could not be rolled back, "
					+ "so it may be dangerous to proceed.  " + "Manual intervention is probably necessary.");
		}

		if (stepStatus == BatchStatus.COMPLETED) {
			if (!allowStartIfComplete) {
				if (isSameJobExecution(stepExecution, lastStepExecution)) {
					// it's always OK to start again in the same JobExecution
					return true;
				}
				// step is complete, false should be returned, indicating that
				// the step should not be started
				return false;
			}
			else {
				return true;
			}
		}

		if (stepStatus == BatchStatus.STOPPED || stepStatus == BatchStatus.FAILED) {
			return true;
		}

		if (stepStatus == BatchStatus.STARTED || stepStatus == BatchStatus.STARTING
				|| stepStatus == BatchStatus.STOPPING) {
			throw new JobExecutionException("Cannot restart step from " + stepStatus + " status.  "
					+ "The old execution may still be executing, so you may need to verify manually that this is the case.");
		}

		throw new JobExecutionException("Cannot restart step from " + stepStatus + " status.  "
				+ "We believe the old execution was abandoned and therefore has been marked as un-restartable.");

	}

	private boolean isSameJobExecution(StepExecution stepExecution, StepExecution lastStepExecution) {
		return stepExecution.getJobExecution().getId() == lastStepExecution.getJobExecution().getId();
	}

}
