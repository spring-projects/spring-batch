/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository.dao;

import java.util.List;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.jspecify.annotations.Nullable;

/**
 * Data Access Object for job instances.
 *
 * @author Lucas Ward
 * @author Robert Kasanicky
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 *
 */
public interface JobInstanceDao {

	/**
	 * Create a JobInstance with given name and parameters.
	 * <p>
	 * PreConditions: JobInstance for given name and parameters must not already exist
	 * <p>
	 * PostConditions: A valid job instance will be returned which has been persisted and
	 * contains an unique Id.
	 * @param jobName {@link String} containing the name of the job.
	 * @param jobParameters {@link JobParameters} containing the parameters for the
	 * JobInstance.
	 * @return JobInstance {@link JobInstance} instance that was created.
	 */
	JobInstance createJobInstance(String jobName, JobParameters jobParameters);

	/**
	 * Find the job instance that matches the given name and parameters. If no matching
	 * job instances are found, then returns null.
	 * @param jobName the name of the job
	 * @param jobParameters the parameters with which the job was executed
	 * @return {@link JobInstance} object matching the job name and {@link JobParameters}
	 * or {@code null}
	 */
	@Nullable JobInstance getJobInstance(String jobName, JobParameters jobParameters);

	/**
	 * Fetch the job instance with the provided identifier.
	 * @param instanceId the job identifier
	 * @return the job instance with this identifier or {@code null} if it doesn't exist
	 */
	@Nullable JobInstance getJobInstance(long instanceId);

	/**
	 * Fetch the JobInstance for the provided JobExecution.
	 * @param jobExecution the JobExecution
	 * @return the JobInstance for the provided execution or {@code null} if it doesn't
	 * exist.
	 */
	// TODO what is the added value of this? client should call
	// jobExecution.getJobInstance()
	@Nullable JobInstance getJobInstance(JobExecution jobExecution);

	/**
	 * Fetch the last job instances with the provided name, sorted backwards by primary
	 * key.
	 * <p>
	 * if using the JdbcJobInstance, you can provide the jobName with a wildcard (e.g.
	 * *Job) to return 'like' job names. (e.g. *Job will return 'someJob' and 'otherJob')
	 * @param jobName the job name
	 * @param start the start index of the instances to return
	 * @param count the maximum number of objects to return
	 * @return the job instances with this name or empty if none
	 */
	List<JobInstance> getJobInstances(String jobName, int start, int count);

	/**
	 * Fetch all job instances for the given job name.
	 * @param jobName the job name
	 * @return the job instances for the given name empty if none
	 * @since 6.0
	 */
	default List<JobInstance> getJobInstances(String jobName) {
		return getJobInstanceIds(jobName).stream().map(jobInstanceId -> getJobInstance(jobInstanceId)).toList();
	}

	/**
	 * Find job instances whose latest execution has the given status, ordered by
	 * descending instance ID. The latest execution is the one with the highest ID.
	 * @param jobName the exact job name
	 * @param status the status of the latest execution
	 * @param start the zero-based offset among matching instances
	 * @param count the maximum number of instances to return
	 * @return the matching page
	 * @throws IllegalArgumentException if the offset or count is negative
	 * @throws UnsupportedOperationException if the implementation does not support this
	 * operation
	 * @since 6.1.2
	 */
	default List<JobInstance> findJobInstances(String jobName, BatchStatus status, int start, int count) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Fetch the last job instance by Id for the given job.
	 * @param jobName name of the job
	 * @return the last job instance by Id if any or null otherwise
	 *
	 * @since 4.2
	 */
	default @Nullable JobInstance getLastJobInstance(String jobName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Fetch all job instance ids for the given job name.
	 * @param jobName name of the job
	 * @return the list of job instance ids, or an empty list if none
	 * @since 6.0
	 */
	default List<Long> getJobInstanceIds(String jobName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Retrieve the names of all jobs for which job instances exist, sorted
	 * alphabetically.
	 * @return the names of all jobs with job instances
	 */
	List<String> getJobNames();

	/**
	 * Fetch the last job instances with the provided name, sorted backwards by primary
	 * key, using a 'like' criteria
	 * @param jobName {@link String} containing the name of the job.
	 * @param start int containing the offset of where list of job instances results
	 * should begin.
	 * @param count int containing the number of job instances to return.
	 * @return a list of {@link JobInstance} for the job name requested.
	 * @deprecated Since v6.0 and scheduled for removal in v6.2. Use
	 * {@link #getJobInstances(String)}
	 */
	@Deprecated(forRemoval = true)
	List<JobInstance> findJobInstancesByName(String jobName, int start, int count);

	/**
	 * Query the repository for the number of unique {@link JobInstance}s associated with
	 * the supplied job name.
	 * @param jobName the name of the job to query for
	 * @return the number of {@link JobInstance}s that exist within the associated job
	 * repository
	 * @throws NoSuchJobException thrown if no Job has the jobName specified.
	 * @deprecated since 6.1 in favor of {@link #countJobInstances(String)}. This DAO has
	 * no access to the registry of known jobs, so it cannot soundly determine whether a
	 * job name is unknown as opposed to simply never having been persisted yet. Scheduled
	 * for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	long getJobInstanceCount(String jobName) throws NoSuchJobException;

	/**
	 * Query the repository for the number of unique {@link JobInstance}s associated with
	 * the supplied job name.
	 * @param jobName the name of the job to query for
	 * @return the number of {@link JobInstance}s that exist within the associated job
	 * repository, or {@code 0} if none is found
	 * @since 6.1
	 */
	default long countJobInstances(String jobName) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Delete the job instance. This method is not expected to delete the associated job
	 * executions. If this is needed, clients of this method should do that manually.
	 * @param jobInstance the job instance to delete
	 * @since 5.0
	 */
	default void deleteJobInstance(JobInstance jobInstance) {
		throw new UnsupportedOperationException();
	}

}
