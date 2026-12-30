/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue.builder;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemReader;
import org.springframework.util.Assert;

/**
 * Builder for {@link BlockingQueueItemReader}.
 *
 * @param <T> type of items to read
 * @since 5.2.0
 * @author Mahmoud Ben Hassine
 */
public class BlockingQueueItemReaderBuilder<T> {

	private BlockingQueue<T> queue;

	private long timeout = 1L;

	private TimeUnit timeUnit = TimeUnit.SECONDS;

	/**
	 * Set the queue to read items from.
	 * @param queue the queue to read items from.
	 * @return this instance of the builder
	 */
	public BlockingQueueItemReaderBuilder<T> queue(BlockingQueue<T> queue) {
		this.queue = queue;
		return this;
	}

	/**
	 * Set the reading timeout. Defaults to 1 second.
	 * @param timeout the reading timeout.
	 * @return this instance of the builder
	 */
	public BlockingQueueItemReaderBuilder<T> timeout(long timeout, TimeUnit timeUnit) {
		this.timeout = timeout;
		this.timeUnit = timeUnit;
		return this;
	}

	/**
	 * Create a configured {@link BlockingQueueItemReader}.
	 * @return a configured {@link BlockingQueueItemReader}.
	 */
	public BlockingQueueItemReader<T> build() {
		Assert.state(this.queue != null, "The blocking queue is required.");
		BlockingQueueItemReader<T> blockingQueueItemReader = new BlockingQueueItemReader<>(this.queue);
		blockingQueueItemReader.setTimeout(this.timeout, this.timeUnit);
		return blockingQueueItemReader;
	}

}
