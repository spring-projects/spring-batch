/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.SingleItemPeekableItemReader;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified SingleItemPeekeableItemReader.
 *
 * @author Glenn Renfro
 * @since 4.0
 */
public class SingleItemPeekableItemReaderBuilder<T> {

	private @Nullable ItemReader<T> delegate;

	/**
	 * The item reader to use as a delegate. Items are read from the delegate and passed
	 * to the caller in {@link SingleItemPeekableItemReader#read()}.
	 * @param delegate the delegate to set
	 * @return this instance for method chaining
	 * @see SingleItemPeekableItemReader#setDelegate(ItemReader)
	 */
	public SingleItemPeekableItemReaderBuilder<T> delegate(ItemReader<T> delegate) {
		this.delegate = delegate;

		return this;
	}

	/**
	 * Returns a fully constructed {@link SingleItemPeekableItemReader}.
	 * @return a new {@link SingleItemPeekableItemReader}
	 */
	public SingleItemPeekableItemReader<T> build() {
		Assert.notNull(this.delegate, "A delegate is required");

		return new SingleItemPeekableItemReader<>(this.delegate);
	}

}
