/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemWriter;
import org.springframework.util.Assert;

/**
 * Builder for {@link SynchronizedItemWriter}.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.1.0
 */
public class SynchronizedItemWriterBuilder<T> {

	private @Nullable ItemWriter<T> delegate;

	/**
	 * The item writer to use as a delegate.
	 * @param delegate the delegate writer to set
	 * @return this instance for method chaining
	 */
	public SynchronizedItemWriterBuilder<T> delegate(ItemWriter<T> delegate) {
		this.delegate = delegate;

		return this;
	}

	/**
	 * Returns a new {@link SynchronizedItemWriter}.
	 * @return a new {@link SynchronizedItemWriter}
	 */
	public SynchronizedItemWriter<T> build() {
		Assert.notNull(this.delegate, "A delegate is required");

		return new SynchronizedItemWriter<>(this.delegate);
	}

}
