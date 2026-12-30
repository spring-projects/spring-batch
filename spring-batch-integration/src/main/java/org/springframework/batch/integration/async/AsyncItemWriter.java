/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.async;

import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * @param <T> the output item type
 * @deprecated since 6.1 in favor of
 * {@link org.springframework.batch.core.step.item.AsyncItemWriter}
 */
@Deprecated(since = "6.1")
public class AsyncItemWriter<T> extends org.springframework.batch.core.step.item.AsyncItemWriter<T> {

	/**
	 * Create a new instance of {@link AsyncItemWriter} with the provided delegate.
	 * @param delegate the delegate item writer
	 * @since 6.0
	 */
	public AsyncItemWriter(ItemWriter<T> delegate) {
		super(delegate);
	}

}
