/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemReader;
import org.springframework.util.Assert;

/**
 * Builder for {@link SynchronizedItemReader}.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.1.0
 */
public class SynchronizedItemReaderBuilder<T> {

	private @Nullable ItemReader<T> delegate;

	/**
	 * The item reader to use as a delegate.
	 * @param delegate the delegate reader to set
	 * @return this instance for method chaining
	 */
	public SynchronizedItemReaderBuilder<T> delegate(ItemReader<T> delegate) {
		this.delegate = delegate;

		return this;
	}

	/**
	 * Returns a new {@link SynchronizedItemReader}.
	 * @return a new {@link SynchronizedItemReader}
	 */
	public SynchronizedItemReader<T> build() {
		Assert.notNull(this.delegate, "A delegate is required");

		return new SynchronizedItemReader<>(this.delegate);
	}

}
