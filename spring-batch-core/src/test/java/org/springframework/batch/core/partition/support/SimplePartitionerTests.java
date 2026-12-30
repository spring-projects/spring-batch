/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition.support;

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Mahmoud Ben Hassine
 */
class SimplePartitionerTests {

	@Test
	void testPartition() {
		// given
		SimplePartitioner partitioner = new SimplePartitioner();

		// when
		Map<String, ExecutionContext> partitions = partitioner.partition(3);

		// then
		assertNotNull(partitions);
		assertEquals(3, partitions.size());
		assertNotNull(partitions.get("partition0"));
		assertNotNull(partitions.get("partition1"));
		assertNotNull(partitions.get("partition2"));
	}

}