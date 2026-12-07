/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.integration.launch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.integration.annotation.ServiceActivator;

/**
 * Message handler which uses strategies to convert a Message into a job and a set of job
 * parameters
 *
 * @author Jonas Partner
 * @author Dave Syer
 * @author Gunnar Hillert
 * @author Mahmoud Ben Hassine
 *
 */
public class JobLaunchingMessageHandler implements JobLaunchRequestHandler {

	private final JobOperator jobOperator;

	/**
	 * @param jobOperator {@link org.springframework.batch.core.launch.JobOperator} used
	 * to execute Spring Batch jobs
	 */
	public JobLaunchingMessageHandler(JobOperator jobOperator) {
		super();
		this.jobOperator = jobOperator;
	}

	@Override
	@ServiceActivator
	public JobExecution launch(JobLaunchRequest request) throws JobExecutionException {
		Job job = request.getJob();
		JobParameters jobParameters = request.getJobParameters();

		return jobOperator.start(job, jobParameters);
	}

}
