/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence.converter;

import org.springframework.batch.core.repository.persistence.JobInstance;

/**
 * @author Mahmoud Ben Hassine
 * @since 5.2.0
 */
public class JobInstanceConverter {

	public org.springframework.batch.core.job.JobInstance toJobInstance(JobInstance source) {
		return new org.springframework.batch.core.job.JobInstance(source.getJobInstanceId(), source.getJobName());
	}

	public JobInstance fromJobInstance(org.springframework.batch.core.job.JobInstance source) {
		JobInstance jobInstance = new JobInstance();
		jobInstance.setJobName(source.getJobName());
		jobInstance.setJobInstanceId(source.getInstanceId());
		return jobInstance;
	}

}
