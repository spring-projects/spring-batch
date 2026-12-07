/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue.builder;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemReader;
import org.springframework.batch.infrastructure.item.queue.builder.BlockingQueueItemReaderBuilder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for {@link BlockingQueueItemReaderBuilder}.
 *
 * @author Mahmoud Ben Hassine
 */
class BlockingQueueItemReaderBuilderTests {

	@Test
	void testMandatoryQueue() {
		assertThrows(IllegalStateException.class, () -> new BlockingQueueItemReaderBuilder<String>().build());
	}

	@Test
	void testBuildReader() {
		// given
		BlockingQueue<String> queue = new ArrayBlockingQueue<>(5);

		// when
		BlockingQueueItemReader<String> reader = new BlockingQueueItemReaderBuilder<String>().queue(queue).build();

		// then
		assertNotNull(reader);
		assertEquals(queue, ReflectionTestUtils.getField(reader, "queue"));
	}

}