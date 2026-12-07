/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue;

import org.springframework.batch.infrastructure.item.ItemReader;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * This is an {@link ItemReader} that reads items from a {@link BlockingQueue}. It stops
 * reading (i.e., returns {@code null}) if no items are available in the queue after a
 * configurable timeout.
 *
 * @param <T> type of items to read.
 * @author Mahmoud Ben Hassine
 * @since 5.2.0
 */
public class BlockingQueueItemReader<T> implements ItemReader<@NonNull T> {

	private final BlockingQueue<T> queue;

	private long timeout = 1L;

	private TimeUnit timeUnit = TimeUnit.SECONDS;

	/**
	 * Create a new {@link BlockingQueueItemReader}.
	 * @param queue the queue to read items from
	 */
	public BlockingQueueItemReader(BlockingQueue<T> queue) {
		this.queue = queue;
	}

	/**
	 * Set the reading timeout and time unit. Defaults to 1 second.
	 * @param timeout the timeout after which the reader stops reading
	 * @param timeUnit the unit of the timeout
	 */
	public void setTimeout(long timeout, TimeUnit timeUnit) {
		this.timeout = timeout;
		this.timeUnit = timeUnit;
	}

	@Override
	public @Nullable T read() throws Exception {
		return this.queue.poll(this.timeout, this.timeUnit);
	}

}