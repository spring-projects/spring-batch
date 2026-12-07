/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.adapter.tasklet;

import org.springframework.batch.core.scope.context.ChunkContext;

public class Task {

	public boolean doWork(ChunkContext chunkContext) {
		chunkContext.getStepContext().getStepExecution().getJobExecution().getExecutionContext().put("done", "yes");
		return true;
	}

}