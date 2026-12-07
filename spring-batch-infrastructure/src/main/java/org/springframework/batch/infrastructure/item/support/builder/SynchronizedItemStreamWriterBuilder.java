/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamWriter;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified {@link SynchronizedItemStreamWriter}.
 *
 * @author Dimitrios Liapis
 * @author Mahmoud Ben Hassine
 */
public class SynchronizedItemStreamWriterBuilder<T> {

	private @Nullable ItemStreamWriter<T> delegate;

	/**
	 * Set the delegate {@link ItemStreamWriter}.
	 * @param delegate the delegate to set
	 * @return this instance for method chaining
	 */
	public SynchronizedItemStreamWriterBuilder<T> delegate(ItemStreamWriter<T> delegate) {
		this.delegate = delegate;

		return this;
	}

	/**
	 * Returns a fully constructed {@link SynchronizedItemStreamWriter}.
	 * @return a new {@link SynchronizedItemStreamWriter}
	 */
	public SynchronizedItemStreamWriter<T> build() {
		Assert.notNull(this.delegate, "A delegate item writer is required");

		return new SynchronizedItemStreamWriter<>(this.delegate);
	}

}
