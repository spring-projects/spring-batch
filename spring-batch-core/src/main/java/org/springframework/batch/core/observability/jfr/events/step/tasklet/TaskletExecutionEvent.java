/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.step.tasklet;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Tasklet Execution")
@Description("Tasklet Execution Event")
@Category({ "Spring Batch", "Step", "Tasklet" })
public class TaskletExecutionEvent extends Event {

	@Label("Step Name")
	public String stepName;

	@Label("Step Execution Id")
	public long stepExecutionId;

	@Label("Tasklet Type")
	public String taskletType;

	@Label("Tasklet Status")
	public String taskletStatus;

	public TaskletExecutionEvent(String stepName, long stepExecutionId, String taskletType) {
		this.taskletType = taskletType;
		this.stepName = stepName;
		this.stepExecutionId = stepExecutionId;
	}

}