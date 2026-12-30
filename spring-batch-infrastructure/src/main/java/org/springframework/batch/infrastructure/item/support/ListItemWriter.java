/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.ArrayList;
import java.util.List;

/**
 * Item writer that writes items to a <code>List</code>.
 *
 * <p>
 * This writer is <b>not</b> thread-safe.
 * </p>
 *
 * @author mminella
 * @author Mahmoud Ben Hassine
 */
public class ListItemWriter<T> implements ItemWriter<T> {

	private final List<T> writtenItems = new ArrayList<>();

	@Override
	public void write(Chunk<? extends T> chunk) throws Exception {
		writtenItems.addAll(chunk.getItems());
	}

	public List<T> getWrittenItems() {
		return this.writtenItems;
	}

}
