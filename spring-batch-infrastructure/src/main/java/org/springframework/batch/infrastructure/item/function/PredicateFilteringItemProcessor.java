/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Predicate;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * A filtering {@link ItemProcessor} that is based on a {@link Predicate}. Items for which
 * the predicate returns {@code true} will be filtered.
 *
 * @param <T> type of item to process
 * @author Mahmoud Ben Hassine
 * @since 5.2
 */
public class PredicateFilteringItemProcessor<T> implements ItemProcessor<T, T> {

	private final Predicate<T> predicate;

	/**
	 * Create a new {@link PredicateFilteringItemProcessor}.
	 * @param predicate the predicate to use to filter items. Must not be {@code null}.
	 */
	public PredicateFilteringItemProcessor(Predicate<T> predicate) {
		Assert.notNull(predicate, "A predicate is required");
		this.predicate = predicate;
	}

	@Override
	public @Nullable T process(T item) throws Exception {
		return this.predicate.test(item) ? null : item;
	}

}