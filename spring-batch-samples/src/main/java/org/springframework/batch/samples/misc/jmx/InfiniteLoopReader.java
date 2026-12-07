/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.misc.jmx;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * ItemReader implementation that will continually return a new object. It's generally
 * useful for testing interruption.
 *
 * @author Lucas Ward
 *
 */
public class InfiniteLoopReader implements ItemReader<Object> {

	@Override
	public @Nullable Object read() throws Exception {
		return new Object();
	}

}
