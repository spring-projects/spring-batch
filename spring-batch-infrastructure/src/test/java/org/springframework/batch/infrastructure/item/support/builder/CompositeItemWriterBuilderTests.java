/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.CompositeItemWriter;
import org.springframework.batch.infrastructure.item.support.builder.CompositeItemWriterBuilder;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @author Glenn Renfro
 * @author Drummond Dawson
 * @author Mahmoud Ben Hassine
 */
class CompositeItemWriterBuilderTests {

	@Test
	@SuppressWarnings("unchecked")
	void testProcess() throws Exception {

		final int NUMBER_OF_WRITERS = 10;
		Chunk<Object> data = Chunk.of(new Object());

		List<ItemWriter<? super Object>> writers = new ArrayList<>();

		for (int i = 0; i < NUMBER_OF_WRITERS; i++) {
			ItemWriter<? super Object> writer = mock();
			writers.add(writer);
		}
		CompositeItemWriter<Object> itemWriter = new CompositeItemWriterBuilder<>().delegates(writers).build();
		itemWriter.write(data);

		for (ItemWriter<? super Object> writer : writers) {
			verify(writer).write(data);
		}

	}

	@Test
	@SuppressWarnings("unchecked")
	void testProcessVarargs() throws Exception {

		Chunk<Object> data = Chunk.of(new Object());

		List<ItemWriter<? super Object>> writers = new ArrayList<>();

		ItemWriter<? super Object> writer1 = mock();
		writers.add(writer1);
		ItemWriter<? super Object> writer2 = mock();
		writers.add(writer2);

		CompositeItemWriter<Object> itemWriter = new CompositeItemWriterBuilder<>().delegates(writer1, writer2).build();
		itemWriter.write(data);

		for (ItemWriter<? super Object> writer : writers) {
			verify(writer).write(data);
		}

	}

	@Test
	void isStreamOpen() throws Exception {
		ignoreItemStream(false);
		ignoreItemStream(true);
	}

	@SuppressWarnings("unchecked")
	private void ignoreItemStream(boolean ignoreItemStream) throws Exception {
		ItemStreamWriter<? super Object> writer = mock();
		Chunk<Object> data = Chunk.of(new Object());
		ExecutionContext executionContext = new ExecutionContext();

		List<ItemWriter<? super Object>> writers = new ArrayList<>();
		writers.add(writer);
		CompositeItemWriter<Object> itemWriter = new CompositeItemWriterBuilder<>().delegates(writers)
			.ignoreItemStream(ignoreItemStream)
			.build();
		itemWriter.open(executionContext);

		int openCount = 0;
		if (!ignoreItemStream) {
			openCount = 1;
		}
		// If user has set ignoreItemStream to true, then it is expected that they opened
		// the delegate writer.
		verify(writer, times(openCount)).open(executionContext);
		itemWriter.write(data);
	}

}
