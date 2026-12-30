/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository.dao;

import java.util.List;
import java.util.Set;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.jspecify.annotations.Nullable;

/**
 * Data Access Object for job executions.
 *
 * @author Lucas Ward
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public interface JobExecutionDao {

	/**
	 * Create a new job execution with an assigned id. This method should not add the job
	 * execution to the job instance (no side effect on the parameter, this is done at the
	 * repository level).
	 * @param jobInstance {@link JobInstance} instance the job execution belongs to.
	 * @param jobParameters {@link JobParameters} of the job execution.
	 * @return a new {@link JobExecution} instance with an assigned id
	 * @since 6.0
	 */
	default JobExecution createJobExecution(JobInstance jobInstance, JobParameters jobParameters) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Update and existing JobExecution.
	 * <p>
	 * Preconditions: jobExecution must have an Id (which can be obtained by the save
	 * method) and a jobInstanceId.
	 * @param jobExecution {@link JobExecution} instance to be updated.
	 */
	void updateJobExecution(JobExecution jobExecution);

	/**
	 * Return all {@link JobExecution}s for given {@link JobInstance}, sorted backwards by
	 * creation order (so the first element is the most recent).
	 * @param jobInstance parent {@link JobInstance} of the {@link JobExecution}s to find.
	 * @return {@link List} containing JobExecutions for the jobInstance.
	 */
	List<JobExecution> findJobExecutions(JobInstance jobInstance);

	/**
	 * Find the last {@link JobExecution} to have been created for a given
	 * {@link JobInstance}.
	 * @param jobInstance the {@link JobInstance}
	 * @return the last {@link JobExecution} to execute for this instance or {@code null}
	 * if no job execution is found for the given job instance.
	 */
	@Nullable JobExecution getLastJobExecution(JobInstance jobInstance);

	/**
	 * @param jobName {@link String} containing the name of the job.
	 * @return all {@link JobExecution} that are still running (or indeterminate state),
	 * i.e. having null end date, for the specified job name.
	 */
	Set<JobExecution> findRunningJobExecutions(String jobName);

	/**
	 * @param executionId {@link Long} containing the id of the execution.
	 * @return the {@link JobExecution} for given identifier.
	 */
	@Nullable JobExecution getJobExecution(long executionId);

	/**
	 * Because it may be possible that the status of a JobExecution is updated while
	 * running, the following method will synchronize only the status and version fields.
	 * @param jobExecution to be updated.
	 */
	void synchronizeStatus(JobExecution jobExecution);

	/**
	 * Delete the given job execution.
	 * @param jobExecution the job execution to delete
	 * @since 5.0
	 */
	default void deleteJobExecution(JobExecution jobExecution) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Delete the parameters associated with the given job execution.
	 * @param jobExecution the job execution for which job parameters should be deleted
	 * @since 5.0
	 */
	default void deleteJobExecutionParameters(JobExecution jobExecution) {
		throw new UnsupportedOperationException();
	}

}
