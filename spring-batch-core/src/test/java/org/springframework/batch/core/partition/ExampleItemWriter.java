/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Dummy {@link ItemWriter}.
 */
public class ExampleItemWriter implements ItemWriter<String> {

	private static final List<String> items = new ArrayList<>();

	public static void clear() {
		items.clear();
	}

	public static List<String> getItems() {
		return items;
	}

	/**
	 * @see ItemWriter#write(Chunk)
	 */
	@Override
	public void write(Chunk<? extends String> data) throws Exception {
		items.addAll(data.getItems());
	}

}
