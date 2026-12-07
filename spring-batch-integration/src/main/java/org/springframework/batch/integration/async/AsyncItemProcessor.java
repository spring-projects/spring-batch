/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.async;

import org.springframework.batch.infrastructure.item.ItemProcessor;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @param <I> the input object type
 * @param <O> the output object type
 * @deprecated since 6.1 in favor of
 * {@link org.springframework.batch.core.step.item.AsyncItemProcessor}
 */
@Deprecated(since = "6.1")
public class AsyncItemProcessor<I, O> extends org.springframework.batch.core.step.item.AsyncItemProcessor<I, O> {

	/**
	 * Create a new {@link AsyncItemProcessor} with the delegate {@link ItemProcessor}.
	 * @param delegate the {@link ItemProcessor} to use as a delegate
	 * @since 6.0
	 */
	public AsyncItemProcessor(ItemProcessor<I, O> delegate) {
		super(delegate);
	}

}
