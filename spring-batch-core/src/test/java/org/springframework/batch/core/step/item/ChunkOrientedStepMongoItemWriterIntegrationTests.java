/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.item;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.data.MongoItemWriter;
import org.springframework.batch.infrastructure.item.data.builder.MongoItemWriterBuilder;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration tests for a chunk-oriented step that writes to MongoDB with a
 * {@link MongoItemWriter} and a {@link MongoTransactionManager}.
 *
 * @author Mahmoud Ben Hassine
 */
@Testcontainers(disabledWithoutDocker = true)
class ChunkOrientedStepMongoItemWriterIntegrationTests {

	private static final DockerImageName MONGODB_IMAGE = DockerImageName.parse("mongo:8.0.11");

	@Container
	static MongoDBContainer mongodb = new MongoDBContainer(MONGODB_IMAGE).withReplicaSet();

	private MongoTemplate mongoTemplate;

	private MongoTransactionManager transactionManager;

	@BeforeEach
	void setUp() {
		MongoDatabaseFactory databaseFactory = new SimpleMongoClientDatabaseFactory(
				mongodb.getConnectionString() + "/test");
		this.mongoTemplate = new MongoTemplate(databaseFactory);
		this.transactionManager = new MongoTransactionManager(databaseFactory);
		this.mongoTemplate.dropCollection("people");
		this.mongoTemplate.getCollection("people").insertOne(new Document("_id", 3));
	}

	@Test
	void testWriteFailureIsSkipped() throws Exception {
		// given
		ChunkOrientedStepBuilder<Document, Document> stepBuilder = stepBuilder();
		stepBuilder.faultTolerant().skip(Exception.class).skipLimit(10);

		// when
		StepExecution stepExecution = execute(stepBuilder);

		// then
		assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
		assertEquals(3, stepExecution.getWriteCount());
		assertEquals(1, stepExecution.getWriteSkipCount());
		assertEquals(List.of(1, 2, 3, 4), ids());
	}

	@Test
	void testWriteFailureRollsBackTheChunk() throws Exception {
		// when
		StepExecution stepExecution = execute(stepBuilder());

		// then
		assertEquals(BatchStatus.FAILED, stepExecution.getStatus());
		assertEquals(0, stepExecution.getWriteCount());
		assertEquals(List.of(3), ids());
	}

	private ChunkOrientedStepBuilder<Document, Document> stepBuilder() {
		MongoItemWriter<Document> writer = new MongoItemWriterBuilder<Document>().template(this.mongoTemplate)
			.collection("people")
			.mode(MongoItemWriter.Mode.INSERT)
			.build();
		// the document with id 3 is already in the collection
		List<Document> items = List.of(new Document("_id", 1), new Document("_id", 2), new Document("_id", 3),
				new Document("_id", 4));
		return new StepBuilder("step", new ResourcelessJobRepository()).<Document, Document>chunk(4)
			.transactionManager(this.transactionManager)
			.reader(new ListItemReader<>(items))
			.writer(writer);
	}

	private StepExecution execute(ChunkOrientedStepBuilder<Document, Document> stepBuilder) throws Exception {
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobExecution jobExecution = jobRepository.createJobExecution(
				jobRepository.createJobInstance("job", jobParameters), jobParameters, new ExecutionContext());
		StepExecution stepExecution = jobRepository.createStepExecution("step", jobExecution);
		stepBuilder.build().execute(stepExecution);
		return stepExecution;
	}

	private List<Object> ids() {
		return this.mongoTemplate.getCollection("people")
			.find()
			.sort(new Document("_id", 1))
			.map(document -> document.get("_id"))
			.into(new ArrayList<>());
	}

}
