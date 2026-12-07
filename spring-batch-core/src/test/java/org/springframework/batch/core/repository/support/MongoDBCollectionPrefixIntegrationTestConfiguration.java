/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.support;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableMongoJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.MongoTransactionManager;

/**
 * Test configuration for a MongoDB job repository using a custom collection prefix. The
 * job repository is configured through {@link EnableMongoJobRepository} only, so that the
 * prefix is exercised end-to-end from the annotation down to the DAOs.
 *
 * @author Myeongha Shin
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableMongoJobRepository(collectionPrefix = MongoDBCollectionPrefixIntegrationTestConfiguration.COLLECTION_PREFIX)
@Import(MongoDBTestInfrastructureConfiguration.class)
class MongoDBCollectionPrefixIntegrationTestConfiguration {

	static final String COLLECTION_PREFIX = "MY_APP_";

	@Bean
	public Job job(JobRepository jobRepository, MongoTransactionManager transactionManager) {
		return new JobBuilder("job", jobRepository)
			.start(new StepBuilder("step1", jobRepository)
				.tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
				.build())
			.next(new StepBuilder("step2", jobRepository)
				.tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
				.build())
			.build();
	}

}
