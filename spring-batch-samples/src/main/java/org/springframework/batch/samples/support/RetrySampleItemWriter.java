/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.support;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Simulates temporary output trouble - requires to retry 3 times to pass successfully.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class RetrySampleItemWriter<T> implements ItemWriter<T> {

	private int counter = 0;

	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		int current = counter;
		counter += items.size();
		if (current < 3 && (counter >= 2 || counter >= 3)) {
			throw new IllegalStateException("Temporary error");
		}
	}

	/**
	 * @return number of times {@link #write(Chunk)} method was called.
	 */
	public int getCounter() {
		return counter;
	}

}
