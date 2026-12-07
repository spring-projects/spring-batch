/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.queue.builder;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.queue.BlockingQueueItemWriter;
import org.springframework.batch.infrastructure.item.queue.builder.BlockingQueueItemWriterBuilder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for {@link BlockingQueueItemWriterBuilder}.
 *
 * @author Mahmoud Ben Hassine
 */
class BlockingQueueItemWriterBuilderTests {

	@Test
	void testMandatoryQueue() {
		assertThrows(IllegalStateException.class, () -> new BlockingQueueItemWriterBuilder<String>().build());
	}

	@Test
	void testBuildWriter() {
		// given
		BlockingQueue<String> queue = new ArrayBlockingQueue<>(5);

		// when
		BlockingQueueItemWriter<String> writer = new BlockingQueueItemWriterBuilder<String>().queue(queue).build();

		// then
		assertNotNull(writer);
		assertEquals(queue, ReflectionTestUtils.getField(writer, "queue"));
	}

}