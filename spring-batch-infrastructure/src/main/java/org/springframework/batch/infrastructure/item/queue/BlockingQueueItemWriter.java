/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.concurrent.BlockingQueue;

import org.jspecify.annotations.NonNull;

/**
 * This is an {@link ItemWriter} that writes items to a {@link BlockingQueue}.
 *
 * @param <T> type of items to write
 * @since 5.2.0
 * @author Mahmoud Ben Hassine
 */
public class BlockingQueueItemWriter<T> implements ItemWriter<@NonNull T> {

	private final BlockingQueue<T> queue;

	/**
	 * Create a new {@link BlockingQueueItemWriter}.
	 * @param queue the queue to write items to
	 */
	public BlockingQueueItemWriter(BlockingQueue<T> queue) {
		this.queue = queue;
	}

	@Override
	public void write(Chunk<? extends @NonNull T> items) throws Exception {
		for (T item : items) {
			this.queue.put(item);
		}
	}

}