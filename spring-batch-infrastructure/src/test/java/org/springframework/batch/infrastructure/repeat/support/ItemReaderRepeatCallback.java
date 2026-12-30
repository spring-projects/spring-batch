/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.repeat.support;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.repeat.RepeatCallback;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class ItemReaderRepeatCallback<T> implements RepeatCallback {

	private final ItemReader<T> reader;

	private final ItemWriter<T> writer;

	public ItemReaderRepeatCallback(ItemReader<T> reader, ItemWriter<T> writer) {
		this.writer = writer;
		this.reader = reader;
	}

	@Override
	public RepeatStatus doInIteration(RepeatContext context) throws Exception {
		T item = reader.read();
		if (item == null) {
			return RepeatStatus.FINISHED;
		}
		writer.write(Chunk.of(item));
		return RepeatStatus.CONTINUABLE;
	}

}
