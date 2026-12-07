/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.launch;

import java.util.Properties;

import org.springframework.batch.core.converter.DefaultJobParametersConverter;
import org.springframework.batch.integration.JobSupport;
import org.springframework.integration.annotation.ServiceActivator;

/**
 * @author Dave Syer
 *
 */
public class JobRequestConverter {

	@ServiceActivator
	public JobLaunchRequest convert(String jobName) {
		Properties properties = new Properties();
		return new JobLaunchRequest(new JobSupport(jobName),
				new DefaultJobParametersConverter().getJobParameters(properties));
	}

}
