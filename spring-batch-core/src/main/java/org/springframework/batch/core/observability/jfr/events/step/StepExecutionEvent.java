/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.step;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Step Execution")
@Description("Step Execution Event")
@Category({ "Spring Batch", "Step" })
public class StepExecutionEvent extends Event {

	@Label("Step Name")
	public String stepName;

	@Label("Job Name")
	public String jobName;

	@Label("Step Execution Id")
	public long stepExecutionId;

	@Label("Job Execution Id")
	public long jobExecutionId;

	@Label("Step Exit Status")
	public String exitStatus;

	public StepExecutionEvent(String stepName, String jobName, long stepExecutionId, long jobExecutionId) {
		this.stepName = stepName;
		this.jobName = jobName;
		this.stepExecutionId = stepExecutionId;
		this.jobExecutionId = jobExecutionId;
	}

}