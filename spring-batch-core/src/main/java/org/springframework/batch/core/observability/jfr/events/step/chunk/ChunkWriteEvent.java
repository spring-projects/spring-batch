/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.observability.jfr.events.step.chunk;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;

@Label("Chunk Write")
@Description("Chunk Write Event")
@Category({ "Spring Batch", "Step", "Chunk" })
public class ChunkWriteEvent extends Event {

	@Label("Step Name")
	public String stepName;

	@Label("Step Execution Id")
	public long stepExecutionId;

	@Label("Chunk Write Status")
	public String chunkWriteStatus;

	@Label("Item Count")
	public long itemCount;

	public ChunkWriteEvent(String stepName, long stepExecutionId, long itemCount) {
		this.itemCount = itemCount;
		this.stepName = stepName;
		this.stepExecutionId = stepExecutionId;
	}

}