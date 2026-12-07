/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Function;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * An {@link ItemProcessor} implementation that delegates to a {@link Function}
 *
 * @author Michael Minella
 * @since 4.0
 */
public class FunctionItemProcessor<I, O> implements ItemProcessor<I, O> {

	private final Function<I, O> function;

	/**
	 * @param function the delegate. Must not be null
	 */
	public FunctionItemProcessor(Function<I, O> function) {
		Assert.notNull(function, "A function is required");
		this.function = function;
	}

	@Override
	public @Nullable O process(I item) throws Exception {
		return this.function.apply(item);
	}

}
