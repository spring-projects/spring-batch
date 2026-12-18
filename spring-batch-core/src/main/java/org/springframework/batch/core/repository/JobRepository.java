/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.step.NoSuchStepException;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.repository.explore.JobExplorer;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * Repository responsible for persistence of batch meta-data entities.
 * </p>
 *
 * @see JobInstance
 * @see JobExecution
 * @see StepExecution
 * @author Lucas Ward
 * @author Dave Syer
 * @author Robert Kasanicky
 * @author David Turanski
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @author Parikshit Dutta
 * @author Yanming Zhou
 * @author Taeik Lim
 */
@SuppressWarnings("removal")
public interface JobRepository extends JobExplorer {

	/*
	 * ===================================================================================
	 * Read operations
	 * ===================================================================================
	 */

	/*
	 * ===================================================================================
	 * Job operations
	 * ===================================================================================
	 */

	/**
	 * Query the repository for all unique {@link JobInstance} names (sorted
	 * alphabetically).
	 * @return the list of job names that have been executed.
	 */
	default List<String> getJobNames() {
		return Collections.emptyList();
	}

	/*
	 * ===================================================================================
	 * Job instance operations
	 * ===================================================================================
	 */

	/**
	 * Fetch {@link JobInstance} values in descending order of creation (and, therefore,
	 * usually, of first execution).
	 * @param jobName The name of the job to query.
	 * @param start The start index of the instances to return.
	 * @param count The maximum number of instances to return.
	 * @return the {@link JobInstance} values up to a maximum of count values.
	 */
	default List<JobInstance> getJobInstances(String jobName, int start, int count) {
		return Collections.emptyList();
	}

	/**
	 * Fetch all {@link JobInstance} values for a given job name.
	 * @param jobName The name of the job.
	 * @return the {@link JobInstance} values.
	 * @since 6.0
	 */
	default List<JobInstance> findJobInstances(String jobName) {
		return Collections.emptyList();
	}

	/**
	 * @param jobInstanceId The ID for the {@link JobInstance} to obtain.
	 * @return the {@code JobInstance} that has this ID, or {@code null} if not found.
	 */
	default @Nullable JobInstance getJobInstance(long jobInstanceId) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Find the last job instance, by ID, for the given job.
	 * @param jobName The name of the job.
	 * @return the last job instance by Id if any or {@code null} otherwise.
	 *
	 * @since 4.2
	 */
	default @Nullable JobInstance getLastJobInstance(String jobName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param jobName {@link String} name of the job.
	 * @param jobParameters {@link JobParameters} parameters for the job instance.
	 * @return the {@link JobInstance} with the given name and parameters, or
	 * {@code null}.
	 *
	 * @since 5.0
	 */
	default @Nullable JobInstance getJobInstance(String jobName, JobParameters jobParameters) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Query the repository for the number of unique {@link JobInstance} objects
	 * associated with the supplied job name.
	 * @param jobName The name of the job for which to query.
	 * @return the number of {@link JobInstance}s that exist within the associated job
	 * repository.
	 * @throws NoSuchJobException thrown when there is no {@link JobInstance} for the
	 * jobName specified.
	 * @deprecated since 6.1 in favor of {@link #countJobInstances(String)}. The job
	 * repository has no access to the registry of known jobs, so it cannot soundly
	 * determine whether a job name is unknown as opposed to simply never having been
	 * persisted yet; validating that a job name is known is a concern of the job operator
	 * at start/restart time. Scheduled for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	default long getJobInstanceCount(String jobName) throws NoSuchJobException {
		throw new UnsupportedOperationException();
	}

	/**
	 * Query the repository for the number of unique {@link JobInstance} objects
	 * associated with the supplied job name.
	 * @param jobName The name of the job for which to query.
	 * @return the number of {@link JobInstance}s that exist within the associated job
	 * repository, or {@code 0} if none is found.
	 * @since 6.1
	 */
	default long countJobInstances(String jobName) {
		throw new UnsupportedOperationException();
	}

	/*
	 * ===================================================================================
	 * Job execution operations
	 * ===================================================================================
	 */

	/**
	 * Retrieve a {@link JobExecution} by its ID. The complete object graph for this
	 * execution should be returned (unless otherwise indicated), including the parent
	 * {@link JobInstance} and associated {@link ExecutionContext} and
	 * {@link StepExecution} instances (also including their execution contexts).
	 * @param executionId The job execution ID.
	 * @return the {@link JobExecution} that has this ID or {@code null} if not found.
	 */
	default @Nullable JobExecution getJobExecution(long executionId) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Retrieve job executions by their job instance. The corresponding step executions
	 * may not be fully hydrated (for example, their execution context may be missing),
	 * depending on the implementation. In that case, use {@link #getStepExecution(long)}
	 * to hydrate them.
	 * @param jobInstance The {@link JobInstance} to query.
	 * @return the list of all executions for the specified {@link JobInstance}.
	 */
	default List<JobExecution> getJobExecutions(JobInstance jobInstance) {
		return Collections.emptyList();
	}

	/**
	 * Find the last {@link JobExecution} that has been created for a given
	 * {@link JobInstance}.
	 * @param jobInstance The {@code JobInstance} for which to find the last
	 * {@code JobExecution}.
	 * @return the last {@code JobExecution} that has been created for this instance or
	 * {@code null} if no job execution is found for the given job instance.
	 *
	 * @since 4.2
	 */
	default @Nullable JobExecution getLastJobExecution(JobInstance jobInstance) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param jobName the name of the job that might have run
	 * @param jobParameters parameters identifying the {@link JobInstance}
	 * @return the last execution of job if exists, null otherwise
	 */
	default @Nullable JobExecution getLastJobExecution(String jobName, JobParameters jobParameters) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Retrieve running job executions. The corresponding step executions may not be fully
	 * hydrated (for example, their execution context may be missing), depending on the
	 * implementation. In that case, use {@link #getStepExecution(long)} to hydrate them.
	 * @param jobName The name of the job.
	 * @return the set of running executions for jobs with the specified name.
	 */
	default Set<JobExecution> findRunningJobExecutions(String jobName) {
		return Collections.emptySet();
	}

	/*
	 * ===================================================================================
	 * Step execution operations
	 * ===================================================================================
	 */

	/**
	 * Retrieve a {@link StepExecution} by its ID and parent {@link JobExecution} ID. The
	 * execution context for the step should be available in the result, and the parent
	 * job execution should have its primitive properties, but it may not contain the job
	 * instance information.
	 * @param jobExecutionId The parent job execution ID.
	 * @param stepExecutionId The step execution ID.
	 * @return the {@link StepExecution} that has this ID or {@code null} if not found.
	 *
	 * @see #getJobExecution(long)
	 * @deprecated since 6.0 in favor of {@link #getStepExecution(long)}
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	default @Nullable StepExecution getStepExecution(long jobExecutionId, long stepExecutionId) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Retrieve a {@link StepExecution} by its ID. The execution context for the step
	 * should be available in the result, and the parent job execution should have its
	 * primitive properties, but it may not contain the job instance information.
	 * @param stepExecutionId The step execution ID.
	 * @return the {@link StepExecution} that has this ID or {@code null} if not found.
	 * @since 6.0
	 */
	default @Nullable StepExecution getStepExecution(long stepExecutionId) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param jobInstance {@link JobInstance} instance containing the step executions.
	 * @param stepName the name of the step execution that might have run.
	 * @return the last execution of step for the given job instance.
	 */
	default @Nullable StepExecution getLastStepExecution(JobInstance jobInstance, String stepName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param jobInstance {@link JobInstance} instance containing the step executions.
	 * @param stepName the name of the step execution that might have run.
	 * @return the execution count of the step within the given job instance.
	 * @deprecated since 6.1 in favor of
	 * {@link #countStepExecutions(JobInstance, String)}. The job repository has no access
	 * to the job's step definitions, so it cannot soundly determine whether a step name
	 * is unknown as opposed to simply never having run yet for this job instance.
	 * Scheduled for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	default long getStepExecutionCount(JobInstance jobInstance, String stepName) throws NoSuchStepException {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param jobInstance {@link JobInstance} instance containing the step executions.
	 * @param stepName the name of the step execution that might have run.
	 * @return the execution count of the step within the given job instance, or {@code 0}
	 * if none is found.
	 * @since 6.1
	 */
	default long countStepExecutions(JobInstance jobInstance, String stepName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Count, among the step executions with the given ids, those that are still running
	 * (see {@link BatchStatus#isRunning()}). Unlike {@link #getJobExecution(long)}, this
	 * does not load any step execution (nor its execution context) in memory, which makes
	 * it suitable for polling the progress of a large number of step executions, such as
	 * the workers of a partitioned step.
	 * @param stepExecutionIds the ids of the step executions to check
	 * @return the number of step executions with one of the given ids that are running,
	 * or {@code 0} if none is found.
	 * @since 6.1
	 */
	default long countRunningStepExecutions(Collection<Long> stepExecutionIds) {
		throw new UnsupportedOperationException();
	}

	/*
	 * ===================================================================================
	 * Write operations
	 * ===================================================================================
	 */

	/**
	 * Create a new {@link JobInstance} with the name and job parameters provided.
	 * @param jobName logical name of the job
	 * @param jobParameters parameters used to execute the job
	 * @return the new {@link JobInstance}
	 */
	JobInstance createJobInstance(String jobName, JobParameters jobParameters);

	/**
	 * Delete the job instance object graph (ie the job instance with all associated job
	 * executions along with their respective object graphs as specified in
	 * {@link #deleteJobExecution(JobExecution)}).
	 * @param jobInstance the job instance to delete
	 * @since 5.0
	 */
	default void deleteJobInstance(JobInstance jobInstance) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Create a {@link JobExecution} for a given {@link JobInstance},
	 * {@link JobParameters} and {@link ExecutionContext}. The {@link JobInstance} must
	 * already exist. The returned {@link JobExecution} will be associated with the
	 * {@link JobInstance} (ie. should be added to the list of
	 * {@link JobInstance#getJobExecutions()}.
	 * @param jobInstance the job instance to which the execution belongs
	 * @param jobParameters the runtime parameters for the job
	 * @param executionContext the execution context to associate with the job execution
	 * @return a valid {@link JobExecution} for the arguments provided
	 * @since 6.0
	 */
	default JobExecution createJobExecution(JobInstance jobInstance, JobParameters jobParameters,
			ExecutionContext executionContext) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Create a new {@link JobInstance} for the given job name and {@link JobParameters},
	 * along with its first {@link JobExecution} (with an empty {@link ExecutionContext}).
	 * <p>
	 * The job instance and the job execution (including its parameters and execution
	 * context) are meant to be created atomically, so that nothing is persisted if any of
	 * these steps fails. The default implementation creates the job instance and then the
	 * job execution in the same call, which makes it atomic when this method runs in a
	 * single transaction, as is the case for job repositories created by the provided
	 * factory beans (where {@code create*} methods are transactional).
	 * @param jobName logical name of the job
	 * @param jobParameters the runtime parameters for the job
	 * @return the new {@link JobExecution}, associated with the new {@link JobInstance}
	 * @since 6.1
	 */
	default JobExecution createJobExecution(String jobName, JobParameters jobParameters) {
		JobInstance jobInstance = createJobInstance(jobName, jobParameters);
		return createJobExecution(jobInstance, jobParameters, new ExecutionContext());
	}

	/**
	 * Update the {@link JobExecution} (but not its {@link ExecutionContext}).
	 * <p>
	 * Preconditions: {@link JobExecution} must contain a valid {@link JobInstance} and be
	 * saved (have an id assigned).
	 * @param jobExecution {@link JobExecution} instance to be updated in the repo.
	 */
	void update(JobExecution jobExecution);

	/**
	 * Persist the updated {@link ExecutionContext} of the given {@link JobExecution}.
	 * @param jobExecution {@link JobExecution} instance to be used to update the context.
	 */
	void updateExecutionContext(JobExecution jobExecution);

	/**
	 * Delete the job execution object graph (ie the job execution with its execution
	 * context, all related step executions and their executions contexts, as well as
	 * associated job parameters)
	 * @param jobExecution the job execution to delete
	 * @since 5.0
	 */
	default void deleteJobExecution(JobExecution jobExecution) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Create a {@link StepExecution} for a given {@link JobExecution} and step name. The
	 * {@link JobExecution} must already exist. The returned {@link StepExecution} should
	 * be associated with the {@link JobExecution} (ie. should be added to the list of
	 * {@link JobExecution#getStepExecutions()}.
	 * @param stepName the name of the step
	 * @param jobExecution the job execution to which the step execution belongs
	 * @return a valid {@link StepExecution} for the arguments provided
	 * @since 6.0
	 */
	default StepExecution createStepExecution(String stepName, JobExecution jobExecution) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Create a {@link StepExecution} for a given {@link JobExecution} and step name. The
	 * {@link JobExecution} must already exist. The returned {@link StepExecution} should
	 * be associated with the {@link JobExecution} (ie. should be added to the list of
	 * {@link JobExecution#getStepExecutions()}.
	 * <p>
	 * The given {@link ExecutionContext} is associated with the new
	 * {@link StepExecution}. The default implementation creates the step execution with
	 * {@link #createStepExecution(String, JobExecution)} and then persists the context
	 * with {@link #updateExecutionContext(StepExecution)}. Implementations are encouraged
	 * to override it in order to persist the context along with the step execution.
	 * @param stepName the name of the step
	 * @param jobExecution the job execution to which the step execution belongs
	 * @param stepExecutionContext the execution context of the step execution, must not
	 * be {@code null} (use an empty context if there is nothing to store)
	 * @return a valid {@link StepExecution} for the arguments provided
	 * @since 6.1
	 */
	default StepExecution createStepExecution(String stepName, JobExecution jobExecution,
			ExecutionContext stepExecutionContext) {
		StepExecution stepExecution = createStepExecution(stepName, jobExecution);
		stepExecution.setExecutionContext(stepExecutionContext);
		updateExecutionContext(stepExecution);
		return stepExecution;
	}

	/**
	 * Create {@link StepExecution}s for a given {@link JobExecution} and step names and
	 * contexts. It's a batch version of
	 * {@link #createStepExecution(String, JobExecution, ExecutionContext)} which executed
	 * in a single transaction.
	 * @param stepNameAndContexts the name and context of the step
	 * @param jobExecution the job execution to which the step execution belongs
	 * @return created {@link StepExecution}s
	 * @see #createStepExecution(String, JobExecution, ExecutionContext)
	 * @since 6.2
	 */
	default Set<StepExecution> createStepExecutions(Map<String, ExecutionContext> stepNameAndContexts,
			JobExecution jobExecution) {
		return stepNameAndContexts.entrySet()
			.stream()
			.map((entry) -> createStepExecution(entry.getKey(), jobExecution, entry.getValue()))
			.collect(Collectors.toUnmodifiableSet());
	}

	/**
	 * Update the {@link StepExecution} (but not its {@link ExecutionContext}).
	 * <p>
	 * Preconditions: {@link StepExecution} must be saved (have an id assigned).
	 * @param stepExecution {@link StepExecution} instance to be updated in the repo.
	 */
	void update(StepExecution stepExecution);

	/**
	 * Persist the updated {@link ExecutionContext}s of the given {@link StepExecution}.
	 * @param stepExecution {@link StepExecution} instance to be used to update the
	 * context.
	 */
	void updateExecutionContext(StepExecution stepExecution);

	/**
	 * Delete the step execution along with its execution context.
	 * @param stepExecution the step execution to delete
	 * @since 5.0
	 */
	default void deleteStepExecution(StepExecution stepExecution) {
		throw new UnsupportedOperationException();
	}

}
