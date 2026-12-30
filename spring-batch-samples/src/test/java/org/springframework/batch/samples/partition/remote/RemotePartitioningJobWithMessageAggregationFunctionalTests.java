/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.partition.remote;

import org.springframework.batch.samples.partitioning.remote.aggregating.ManagerConfiguration;
import org.springframework.batch.samples.partitioning.remote.aggregating.WorkerConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * The manager step of the job under test will create 3 partitions for workers to process.
 *
 * @author Mahmoud Ben Hassine
 */
@SpringJUnitConfig(classes = { ManagerConfiguration.class })
class RemotePartitioningJobWithMessageAggregationFunctionalTests extends RemotePartitioningJobFunctionalTests {

	@Override
	protected Class<WorkerConfiguration> getWorkerConfigurationClass() {
		return WorkerConfiguration.class;
	}

}
