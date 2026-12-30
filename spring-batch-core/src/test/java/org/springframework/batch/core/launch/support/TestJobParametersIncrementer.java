/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.job.parameters.JobParametersIncrementer;

public class TestJobParametersIncrementer implements JobParametersIncrementer {

	@Override
	public JobParameters getNext(@Nullable JobParameters parameters) {
		return new JobParametersBuilder().addString("foo", "spam").toJobParameters();
	}

}
