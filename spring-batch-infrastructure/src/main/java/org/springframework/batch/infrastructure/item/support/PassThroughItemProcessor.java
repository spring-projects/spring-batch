/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemProcessor;

/**
 * Simple {@link ItemProcessor} that does nothing - simply passes its argument through to
 * the caller. Useful as a default when the reader and writer in a business process deal
 * with items of the same type, and no transformations are required.
 *
 * @author Dave Syer
 *
 */
public class PassThroughItemProcessor<T> implements ItemProcessor<T, T> {

	/**
	 * Just returns the item back to the caller.
	 * @return the item
	 * @see ItemProcessor#process(Object)
	 */
	@Override
	public @Nullable T process(T item) throws Exception {
		return item;
	}

}
