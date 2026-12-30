/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamReader;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified SynchronizedItemStreamReader.
 *
 * @author Glenn Renfro
 * @since 4.0
 */
public class SynchronizedItemStreamReaderBuilder<T> {

	private @Nullable ItemStreamReader<T> delegate;

	/**
	 * The item stream reader to use as a delegate. Items are read from the delegate and
	 * passed to the caller in {@link SynchronizedItemStreamReader#read()}.
	 * @param delegate the delegate to set
	 * @return this instance for method chaining
	 * @see SynchronizedItemStreamReader#setDelegate(ItemStreamReader)
	 */
	public SynchronizedItemStreamReaderBuilder<T> delegate(ItemStreamReader<T> delegate) {
		this.delegate = delegate;

		return this;
	}

	/**
	 * Returns a fully constructed {@link SynchronizedItemStreamReader}.
	 * @return a new {@link SynchronizedItemStreamReader}
	 */
	public SynchronizedItemStreamReader<T> build() {
		Assert.notNull(this.delegate, "A delegate is required");

		return new SynchronizedItemStreamReader<>(this.delegate);
	}

}
