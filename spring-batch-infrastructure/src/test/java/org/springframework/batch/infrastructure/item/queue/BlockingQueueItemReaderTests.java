/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemReader;
import org.springframework.batch.infrastructure.item.queue.builder.BlockingQueueItemReaderBuilder;

/**
 * Test class for {@link BlockingQueueItemReader}.
 *
 * @author Mahmoud Ben Hassine
 */
class BlockingQueueItemReaderTests {

	@Test
	void testRead() throws Exception {
		// given
		BlockingQueue<String> queue = new ArrayBlockingQueue<>(10);
		queue.put("foo");
		BlockingQueueItemReader<String> reader = new BlockingQueueItemReaderBuilder<String>().queue(queue)
			.timeout(10, TimeUnit.MILLISECONDS)
			.build();

		// when & then
		Assertions.assertEquals("foo", reader.read());
		Assertions.assertNull(reader.read());
	}

}