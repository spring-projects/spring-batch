/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.beans.factory.InitializingBean;

public class JobStartupRunner implements InitializingBean {

	private Job job;

	public void setJob(Job job) {
		this.job = job;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		JobExecution jobExecution = new JobExecution(11L, new JobInstance(11L, "test"), new JobParameters());
		job.execute(jobExecution);
		// expect no errors
	}

}
