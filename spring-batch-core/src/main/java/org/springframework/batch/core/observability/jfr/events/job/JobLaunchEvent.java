/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.job;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Job Launch Request")
@Description("Job Launch Request Event")
@Category({ "Spring Batch", "Job" })
public class JobLaunchEvent extends Event {

	@Label("Job Name")
	public String jobName;

	@Label("Job Parameters")
	public String jobParameters;

	public JobLaunchEvent(String jobName, String jobParameters) {
		this.jobParameters = jobParameters;
		this.jobName = jobName;
	}

}