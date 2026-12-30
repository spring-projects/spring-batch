/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.support;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Shared MongoDB test infrastructure.
 *
 * @author Myeongha Shin
 */
@Configuration
public class MongoDBTestInfrastructureConfiguration {

	private static final DockerImageName MONGODB_IMAGE = DockerImageName.parse("mongo:8.0.11");

	@Bean(initMethod = "start")
	public MongoDBContainer mongoDBContainer() {
		return new MongoDBContainer(MONGODB_IMAGE).withReplicaSet();
	}

	@Bean
	public MongoDatabaseFactory mongoDatabaseFactory(MongoDBContainer mongoDBContainer) {
		return new SimpleMongoClientDatabaseFactory(mongoDBContainer.getConnectionString() + "/test");
	}

	@Bean
	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory) {
		MongoTemplate template = new MongoTemplate(mongoDatabaseFactory);
		MappingMongoConverter converter = (MappingMongoConverter) template.getConverter();
		converter.setMapKeyDotReplacement(".");
		return template;
	}

	@Bean
	public MongoTransactionManager transactionManager(MongoDatabaseFactory mongoDatabaseFactory) {
		MongoTransactionManager mongoTransactionManager = new MongoTransactionManager();
		mongoTransactionManager.setDatabaseFactory(mongoDatabaseFactory);
		mongoTransactionManager.afterPropertiesSet();
		return mongoTransactionManager;
	}

}
