/*
 * Copyright 2024-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.core.repository.support;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.codecs.configuration.CodecConfigurationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameter;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Repository tests using MongoDB DAOs (rather than mocks).
 *
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 * @author WooSeung Kim
 */
@DirtiesContext
@Testcontainers(disabledWithoutDocker = true)
@SpringJUnitConfig(MongoDBIntegrationTestConfiguration.class)
public class MongoDBJobRepositoryIntegrationTests extends AbstractJobRepositoryIntegrationTests {

	@Autowired
	private MongoTemplate mongoTemplate;

	@BeforeEach
	public void setUp() throws IOException {
		Files
			.lines(new FileSystemResource("src/main/resources/org/springframework/batch/core/schema-drop-mongodb.jsonl")
				.getFilePath())
			.forEach(mongoTemplate::executeCommand);
		Files
			.lines(new FileSystemResource("src/main/resources/org/springframework/batch/core/schema-mongodb.jsonl")
				.getFilePath())
			.forEach(mongoTemplate::executeCommand);
	}

	@Test
	void testJobExecution(@Autowired JobOperator jobOperator, @Autowired JobRepository jobRepository,
			@Autowired Job job) throws Exception {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo")
			.addLocalDateTime("runtime", LocalDateTime.now())
			.toJobParameters();

		// when
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		// then
		Assertions.assertNotNull(jobExecution);
		Assertions.assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());

		MongoCollection<Document> jobInstancesCollection = mongoTemplate.getCollection("BATCH_JOB_INSTANCE");
		MongoCollection<Document> jobExecutionsCollection = mongoTemplate.getCollection("BATCH_JOB_EXECUTION");
		MongoCollection<Document> stepExecutionsCollection = mongoTemplate.getCollection("BATCH_STEP_EXECUTION");

		Assertions.assertEquals(1, jobInstancesCollection.countDocuments());
		Assertions.assertEquals(1, jobExecutionsCollection.countDocuments());
		Assertions.assertEquals(2, stepExecutionsCollection.countDocuments());
		JobExecution reloaded = jobRepository.getJobExecution(jobExecution.getId());
		Assertions.assertEquals(List.of("step1", "step2"),
				reloaded.getStepExecutions().stream().map(StepExecution::getStepName).sorted().toList());

		// dump results for inspection
		dump(jobInstancesCollection, "job instance = ");
		dump(jobExecutionsCollection, "job execution = ");
		dump(stepExecutionsCollection, "step execution = ");
	}

	@Test
	void testReloadedJobExecutionListsEachStepOnceWithTheCollectionStatus(@Autowired JobRepository jobRepository) {
		// given
		JobExecution jobExecution = createJobExecution(jobRepository, "job", "step");
		StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();
		stepExecution.setStatus(BatchStatus.COMPLETED);
		stepExecution.setEndTime(LocalDateTime.now());
		stepExecution.setReadCount(5);
		jobRepository.update(stepExecution);
		JobInstance jobInstance = jobExecution.getJobInstance();

		// when
		JobExecution reloaded = jobRepository.getJobExecution(jobExecution.getId());

		// then
		Assertions.assertEquals(1, reloaded.getStepExecutions().size(), reloaded.getStepExecutions().toString());
		StepExecution reloadedStepExecution = reloaded.getStepExecutions().iterator().next();
		Assertions.assertEquals(BatchStatus.COMPLETED, reloadedStepExecution.getStatus());
		Assertions.assertEquals(5, reloadedStepExecution.getReadCount());
		Assertions.assertEquals(1, jobRepository.getJobExecutions(jobInstance).get(0).getStepExecutions().size());
		Assertions.assertEquals(1, jobRepository.getLastJobExecution(jobInstance).getStepExecutions().size());
		Assertions.assertEquals(1,
				jobRepository.findRunningJobExecutions("job").iterator().next().getStepExecutions().size());
	}

	@Test
	void testSavingReloadedJobExecutionDoesNotGrowEmbeddedStepExecutions(@Autowired JobRepository jobRepository) {
		// given
		long jobExecutionId = createJobExecution(jobRepository, "job", "step1", "step2").getId();
		List<Integer> sizes = new ArrayList<>();

		// when
		for (int i = 0; i < 4; i++) {
			JobExecution reloaded = jobRepository.getJobExecution(jobExecutionId);
			sizes.add(reloaded.getStepExecutions().size());
			reloaded.upgradeStatus(BatchStatus.ABANDONED);
			jobRepository.update(reloaded);
		}

		// then
		Assertions.assertEquals(List.of(2, 2, 2, 2), sizes);
		Document document = mongoTemplate.getCollection("BATCH_JOB_EXECUTION")
			.find(new Document("jobExecutionId", jobExecutionId))
			.first();
		Assertions.assertTrue(document.getList("stepExecutions", Object.class, List.of()).size() <= 2);
	}

	private static JobExecution createJobExecution(JobRepository jobRepository, String jobName, String... stepNames) {
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo").toJobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance(jobName, jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());
		for (String stepName : stepNames) {
			jobRepository.createStepExecution(stepName, jobExecution);
		}
		jobExecution.setStatus(BatchStatus.STARTED);
		jobExecution.setStartTime(LocalDateTime.now());
		jobRepository.update(jobExecution);
		return jobExecution;
	}

	@Test
	void testJobInstanceShouldNotBeCreatedWhenJobParametersAreInvalid(@Autowired JobOperator jobOperator,
			@Autowired JobRepository jobRepository, @Autowired MongoTransactionManager transactionManager) {
		// given
		Job job = new JobBuilder("jobWithRejectingValidator", jobRepository)
			.start(new StepBuilder("step", jobRepository)
				.tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
				.build())
			.validator(parameters -> {
				throw new InvalidJobParametersException("Job parameters are not valid");
			})
			.build();
		JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo").toJobParameters();

		// when
		Assertions.assertThrows(InvalidJobParametersException.class, () -> jobOperator.start(job, jobParameters));

		// then
		assertNothingPersisted();
	}

	@Test
	void testJobInstanceShouldNotBeCreatedWhenJobParametersCannotBePersisted(@Autowired JobOperator jobOperator,
			@Autowired Job job) {
		// given: java.time.Year has no MongoDB codec
		JobParameters jobParameters = new JobParameters(Set.of(new JobParameter<>("year", Year.of(2026), Year.class)));

		// when
		Assertions.assertThrows(CodecConfigurationException.class, () -> jobOperator.start(job, jobParameters));

		// then
		assertNothingPersisted();
	}

	@Test
	void testCreateJobInstanceAndExecutionShouldBeAtomic(@Autowired JobRepository jobRepository) {
		// given: java.time.Year has no MongoDB codec
		JobParameters jobParameters = new JobParameters(Set.of(new JobParameter<>("year", Year.of(2026), Year.class)));

		// when
		Assertions.assertThrows(CodecConfigurationException.class,
				() -> jobRepository.createJobExecution("job", jobParameters));

		// then
		Assertions.assertNull(jobRepository.getJobInstance("job", jobParameters));
		assertNothingPersisted();
	}

	private void assertNothingPersisted() {
		Assertions.assertEquals(0, mongoTemplate.getCollection("BATCH_JOB_INSTANCE").countDocuments());
		Assertions.assertEquals(0, mongoTemplate.getCollection("BATCH_JOB_EXECUTION").countDocuments());
	}

	@Test
	void testParallelJobExecution(@Autowired JobOperator jobOperator, @Autowired Job job) throws Exception {
		int parallelJobs = 10;
		Thread[] threads = new Thread[parallelJobs];
		JobExecution[] executions = new JobExecution[parallelJobs];

		for (int i = 0; i < parallelJobs; i++) {
			final int idx = i;
			threads[i] = new Thread(() -> {
				JobParameters jobParameters = new JobParametersBuilder().addString("name", "foo" + idx)
					.addLocalDateTime("runtime", LocalDateTime.now())
					.toJobParameters();
				try {
					executions[idx] = jobOperator.start(job, jobParameters);
				}
				catch (Exception e) {
					throw new RuntimeException(e);
				}
			});
			threads[i].start();
		}

		for (Thread t : threads) {
			t.join();
		}

		for (JobExecution exec : executions) {
			Assertions.assertNotNull(exec);
			Assertions.assertEquals(ExitStatus.COMPLETED, exec.getExitStatus());
		}

		MongoCollection<Document> jobInstancesCollection = mongoTemplate.getCollection("BATCH_JOB_INSTANCE");
		MongoCollection<Document> jobExecutionsCollection = mongoTemplate.getCollection("BATCH_JOB_EXECUTION");
		MongoCollection<Document> stepExecutionsCollection = mongoTemplate.getCollection("BATCH_STEP_EXECUTION");

		Assertions.assertEquals(parallelJobs, jobInstancesCollection.countDocuments());
		Assertions.assertEquals(parallelJobs, jobExecutionsCollection.countDocuments());
		Assertions.assertEquals(parallelJobs * 2, stepExecutionsCollection.countDocuments());

		// dump results for inspection
		dump(jobInstancesCollection, "job instance = ");
		dump(jobExecutionsCollection, "job execution = ");
		dump(stepExecutionsCollection, "step execution = ");
	}

	private static void dump(MongoCollection<Document> collection, String prefix) {
		for (Document document : collection.find()) {
			System.out.println(prefix + document.toJson());
		}
	}

}
