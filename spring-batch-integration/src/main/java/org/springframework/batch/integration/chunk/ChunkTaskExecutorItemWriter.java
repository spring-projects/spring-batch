/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import org.springframework.batch.core.step.item.ChunkProcessor;
import org.springframework.core.task.TaskExecutor;

/**
 * @param <T> type of items
 * @author Mahmoud Ben Hassine
 * @since 6.0
 * @deprecated since 6.1 in favor of
 * {@link org.springframework.batch.core.step.item.ChunkTaskExecutorItemWriter}
 */
@Deprecated(since = "6.1")
public class ChunkTaskExecutorItemWriter<T>
		extends org.springframework.batch.core.step.item.ChunkTaskExecutorItemWriter<T> {

	/**
	 * Create a new {@link ChunkTaskExecutorItemWriter}.
	 * @param chunkRequestProcessor the chunk processor to process chunks
	 * @param taskExecutor the task executor to submit chunk processing tasks to
	 */
	public ChunkTaskExecutorItemWriter(ChunkProcessor<T> chunkRequestProcessor, TaskExecutor taskExecutor) {
		super(chunkRequestProcessor, taskExecutor);
	}

}
