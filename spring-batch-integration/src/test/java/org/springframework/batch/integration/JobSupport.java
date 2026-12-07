/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;

public class JobSupport implements Job {

	String name;

	public JobSupport(String name) {
		this.name = name;
	}

	@Override
	public void execute(JobExecution execution) {
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isRestartable() {
		return false;
	}

}
