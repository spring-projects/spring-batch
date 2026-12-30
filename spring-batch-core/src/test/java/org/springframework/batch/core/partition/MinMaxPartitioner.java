/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.partition;

import java.util.Map;

import org.springframework.batch.core.partition.support.SimplePartitioner;
import org.springframework.batch.infrastructure.item.ExecutionContext;

/**
 * @author Dave Syer
 *
 */
public class MinMaxPartitioner extends SimplePartitioner {

	@Override
	public Map<String, ExecutionContext> partition(int gridSize) {
		Map<String, ExecutionContext> partition = super.partition(gridSize);
		int total = 8; // The number of items in the ExampleItemReader
		int range = total / gridSize;
		int i = 0;
		for (ExecutionContext context : partition.values()) {
			int min = i++ * range;
			int max = Math.min(total, i * range);
			context.putInt("min", min);
			context.putInt("max", max);
		}
		return partition;
	}

}
