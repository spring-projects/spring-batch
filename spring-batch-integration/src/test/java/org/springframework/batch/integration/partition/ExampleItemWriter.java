/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.partition;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Dummy {@link ItemWriter}.
 */
public class ExampleItemWriter implements ItemWriter<Object> {

	/**
	 * @see ItemWriter#write(Chunk)
	 */
	@Override
	public void write(Chunk<?> data) {
	}

}
