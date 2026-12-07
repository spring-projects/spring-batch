/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.step.chunk;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Item Read")
@Description("Item Read Event")
@Category({ "Spring Batch", "Step", "Chunk" })
public class ItemReadEvent extends Event {

	@Label("Step Name")
	public String stepName;

	@Label("Step Execution Id")
	public long stepExecutionId;

	@Label("Item Read Status")
	public String itemReadStatus;

	public ItemReadEvent(String stepName, long stepExecutionId) {
		this.stepName = stepName;
		this.stepExecutionId = stepExecutionId;
	}

}