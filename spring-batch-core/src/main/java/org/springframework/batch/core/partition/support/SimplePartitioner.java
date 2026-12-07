/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.partition.support;

import java.util.HashMap;
import java.util.Map;

import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.util.CollectionUtils;

/**
 * Simplest possible implementation of {@link Partitioner}. Just creates a set of empty
 * {@link ExecutionContext} instances, and labels them as
 * <code>{partition0, partition1, ..., partitionN}</code>, where <code>N</code> is the
 * grid size - 1.
 *
 * @author Dave Syer
 * @since 2.0
 */
public class SimplePartitioner implements Partitioner {

	private static final String PARTITION_KEY = "partition";

	@Override
	public Map<String, ExecutionContext> partition(int gridSize) {
		Map<String, ExecutionContext> map = CollectionUtils.newHashMap(gridSize);
		for (int i = 0; i < gridSize; i++) {
			map.put(PARTITION_KEY + i, new ExecutionContext());
		}
		return map;
	}

}
