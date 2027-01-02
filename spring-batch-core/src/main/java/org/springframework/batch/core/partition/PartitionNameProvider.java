/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.partition;

import org.springframework.batch.core.partition.support.SimplePartitioner;

import java.util.Collection;

/**
 * <p>
 * Optional interface for {@link Partitioner} implementations that need to use a custom
 * naming scheme for partitions. It is not necessary to implement this interface if a
 * partitioner extends {@link SimplePartitioner} and re-uses the default partition names.
 * </p>
 * <p>
 * If a partitioner does implement this interface, however, on a restart the
 * {@link Partitioner#partition(int)} method is not called again if previous executions
 * created the step executions of all partitions. Instead, the partitions are re-used and
 * matched by name with the results of
 * {@link PartitionNameProvider#getPartitionNames(int)}. If no partition step execution
 * was created, {@link Partitioner#partition(int)} is called again. If some were created
 * but one of the names has none, the step fails. This can be a useful performance
 * optimisation if the partitioning process is expensive.
 * </p>
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1.3
 *
 */
public interface PartitionNameProvider {

	Collection<String> getPartitionNames(int gridSize);

}
