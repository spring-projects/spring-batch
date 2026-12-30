/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue.builder;

import java.util.concurrent.BlockingQueue;

import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemWriter;
import org.springframework.util.Assert;

/**
 * Builder for a {@link BlockingQueueItemWriter}.
 *
 * @param <T> type of items to write
 * @since 5.2.0
 * @author Mahmoud Ben Hassine
 */
public class BlockingQueueItemWriterBuilder<T> {

	private BlockingQueue<T> queue;

	/**
	 * Create a new {@link BlockingQueueItemWriterBuilder}
	 * @param queue the queue to write items to
	 * @return this instance of the builder
	 */
	public BlockingQueueItemWriterBuilder<T> queue(BlockingQueue<T> queue) {
		this.queue = queue;
		return this;
	}

	/**
	 * Create a configured {@link BlockingQueueItemWriter}.
	 * @return a configured {@link BlockingQueueItemWriter}.
	 */
	public BlockingQueueItemWriter<T> build() {
		Assert.state(this.queue != null, "The blocking queue is required.");
		return new BlockingQueueItemWriter<>(this.queue);
	}

}
