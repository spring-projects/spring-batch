/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Consumer;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.util.Assert;

/**
 * Adapter for a {@link Consumer} to an {@link ItemWriter}.
 *
 * @param <T> type of items to write
 * @author Mahmoud Ben Hassine
 * @since 5.2
 */
public class ConsumerItemWriter<T> implements ItemWriter<T> {

	private final Consumer<T> consumer;

	/**
	 * Create a new {@link ConsumerItemWriter}.
	 * @param consumer the consumer to use to write items. Must not be {@code null}.
	 */
	public ConsumerItemWriter(Consumer<T> consumer) {
		Assert.notNull(consumer, "A consumer is required");
		this.consumer = consumer;
	}

	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		items.forEach(this.consumer);
	}

}