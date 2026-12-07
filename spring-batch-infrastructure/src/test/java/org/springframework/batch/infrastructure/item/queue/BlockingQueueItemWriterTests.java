/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemWriter;
import org.springframework.batch.infrastructure.item.queue.builder.BlockingQueueItemWriterBuilder;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for {@link BlockingQueueItemWriter}.
 *
 * @author Mahmoud Ben Hassine
 */
class BlockingQueueItemWriterTests {

	@Test
	void testWrite() throws Exception {
		// given
		BlockingQueue<String> queue = new ArrayBlockingQueue<>(10);
		BlockingQueueItemWriter<String> writer = new BlockingQueueItemWriterBuilder<String>().queue(queue).build();

		// when
		writer.write(Chunk.of("foo", "bar"));

		// then
		assertTrue(queue.containsAll(List.of("foo", "bar")));
	}

}