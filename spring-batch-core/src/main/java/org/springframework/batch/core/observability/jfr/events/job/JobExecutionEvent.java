/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.job;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Job Execution")
@Description("Job Execution Event")
@Category({ "Spring Batch", "Job" })
public class JobExecutionEvent extends Event {

	@Label("Job Name")
	public String jobName;

	@Label("Job Instance Id")
	public long jobInstanceId;

	@Label("Job Execution Id")
	public long jobExecutionId;

	@Label("Job Exit Status")
	public String exitStatus;

	public JobExecutionEvent(String jobName, long jobInstanceId, long jobExecutionId) {
		this.jobName = jobName;
		this.jobInstanceId = jobInstanceId;
		this.jobExecutionId = jobExecutionId;
	}

}