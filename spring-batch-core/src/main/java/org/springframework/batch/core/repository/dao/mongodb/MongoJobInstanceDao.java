/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.dao.mongodb;

import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.DefaultJobKeyGenerator;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.JobKeyGenerator;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.repository.dao.AbstractMongoBatchMetadataDao;
import org.springframework.batch.core.repository.dao.JobInstanceDao;
import org.springframework.batch.core.repository.persistence.converter.JobInstanceConverter;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;
import org.springframework.util.Assert;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

/**
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 * @author Myeongha Shin
 * @since 5.2.0
 */
public class MongoJobInstanceDao extends AbstractMongoBatchMetadataDao implements JobInstanceDao {

	private static final String COLLECTION_NAME = "JOB_INSTANCE";

	private final MongoOperations mongoOperations;

	private @Nullable DataFieldMaxValueIncrementer jobInstanceIncrementer;

	private JobKeyGenerator jobKeyGenerator = new DefaultJobKeyGenerator();

	private final JobInstanceConverter jobInstanceConverter = new JobInstanceConverter();

	public MongoJobInstanceDao(MongoOperations mongoOperations) {
		Assert.notNull(mongoOperations, "mongoOperations must not be null.");
		this.mongoOperations = mongoOperations;
	}

	public void setJobKeyGenerator(JobKeyGenerator jobKeyGenerator) {
		this.jobKeyGenerator = jobKeyGenerator;
	}

	public void setJobInstanceIncrementer(DataFieldMaxValueIncrementer jobInstanceIncrementer) {
		this.jobInstanceIncrementer = jobInstanceIncrementer;
	}

	/*
	 * The incrementer is created lazily so that it picks up the configured collection
	 * prefix, whenever it is set. It is typically injected by the enclosing factory bean.
	 */
	private DataFieldMaxValueIncrementer getJobInstanceIncrementer() {
		if (this.jobInstanceIncrementer == null) {
			MongoSequenceIncrementer incrementer = new MongoSequenceIncrementer(this.mongoOperations,
					getSequenceName(DEFAULT_JOB_INSTANCE_INCREMENTER_NAME));
			incrementer.setCollectionPrefix(getCollectionPrefix());
			this.jobInstanceIncrementer = incrementer;
		}
		return this.jobInstanceIncrementer;
	}

	@Override
	public JobInstance createJobInstance(String jobName, JobParameters jobParameters) {
		Assert.notNull(jobName, "Job name must not be null.");
		Assert.notNull(jobParameters, "JobParameters must not be null.");

		Assert.state(getJobInstance(jobName, jobParameters) == null, "JobInstance must not already exist");

		org.springframework.batch.core.repository.persistence.JobInstance jobInstanceToSave = new org.springframework.batch.core.repository.persistence.JobInstance();
		jobInstanceToSave.setJobName(jobName);
		String key = this.jobKeyGenerator.generateKey(jobParameters);
		jobInstanceToSave.setJobKey(key);
		long instanceId = getJobInstanceIncrementer().nextLongValue();
		jobInstanceToSave.setJobInstanceId(instanceId);
		this.mongoOperations.insert(jobInstanceToSave, getCollectionName(COLLECTION_NAME));

		JobInstance jobInstance = new JobInstance(instanceId, jobName);
		jobInstance.incrementVersion(); // TODO is this needed?
		return jobInstance;
	}

	@Override
	public JobInstance getJobInstance(String jobName, JobParameters jobParameters) {
		String key = this.jobKeyGenerator.generateKey(jobParameters);
		Query query = query(where("jobName").is(jobName).and("jobKey").is(key));
		org.springframework.batch.core.repository.persistence.JobInstance jobInstance = this.mongoOperations.findOne(
				query, org.springframework.batch.core.repository.persistence.JobInstance.class,
				getCollectionName(COLLECTION_NAME));
		return jobInstance != null ? this.jobInstanceConverter.toJobInstance(jobInstance) : null;
	}

	@Override
	public JobInstance getJobInstance(long instanceId) {
		Query query = query(where("jobInstanceId").is(instanceId));
		org.springframework.batch.core.repository.persistence.JobInstance jobInstance = this.mongoOperations.findOne(
				query, org.springframework.batch.core.repository.persistence.JobInstance.class,
				getCollectionName(COLLECTION_NAME));
		return jobInstance != null ? this.jobInstanceConverter.toJobInstance(jobInstance) : null;
	}

	@Override
	public JobInstance getJobInstance(JobExecution jobExecution) {
		return getJobInstance(jobExecution.getJobInstance().getId());
	}

	@Override
	public List<JobInstance> getJobInstances(String jobName, int start, int count) {
		if (count == 0) {
			return Collections.emptyList();
		}
		Query query = query(where("jobName").is(jobName)).with(Sort.by(Sort.Order.desc("jobInstanceId")))
			.skip(start)
			.limit(count);
		return this.mongoOperations
			.find(query, org.springframework.batch.core.repository.persistence.JobInstance.class,
					getCollectionName(COLLECTION_NAME))
			.stream()
			.map(this.jobInstanceConverter::toJobInstance)
			.toList();
	}

	@Override
	public List<JobInstance> findJobInstances(String jobName, BatchStatus status, int start, int count) {
		Assert.isTrue(start >= 0, "start must be non-negative");
		Assert.isTrue(count >= 0, "count must be non-negative");
		if (count == 0) {
			return List.of();
		}
		LookupOperation latestExecution = LookupOperation.newLookup()
			.from(getCollectionName("JOB_EXECUTION"))
			.localField("jobInstanceId")
			.foreignField("jobInstanceId")
			.pipeline(Aggregation.sort(Sort.Direction.DESC, "jobExecutionId"), Aggregation.limit(1))
			.as("latestExecution");
		Aggregation aggregation = Aggregation.newAggregation(Aggregation.match(where("jobName").is(jobName)),
				latestExecution, Aggregation.match(where("latestExecution.status").is(status.name())),
				Aggregation.sort(Sort.Direction.DESC, "jobInstanceId"), Aggregation.skip((long) start),
				Aggregation.limit(count));
		return this.mongoOperations
			.aggregate(aggregation, getCollectionName(COLLECTION_NAME),
					org.springframework.batch.core.repository.persistence.JobInstance.class)
			.getMappedResults()
			.stream()
			.map(this.jobInstanceConverter::toJobInstance)
			.toList();
	}

	/**
	 * Fetch all job instances for the given job name.
	 * @param jobName the job name
	 * @return the job instances for the given name empty if none
	 * @since 6.0
	 */
	@Override
	public List<JobInstance> getJobInstances(String jobName) {
		Query query = query(where("jobName").is(jobName));
		return this.mongoOperations
			.find(query, org.springframework.batch.core.repository.persistence.JobInstance.class,
					getCollectionName(COLLECTION_NAME))
			.stream()
			.map(this.jobInstanceConverter::toJobInstance)
			.toList();
	}

	@Override
	public List<Long> getJobInstanceIds(String jobName) {
		Query query = query(where("jobName").is(jobName));
		return this.mongoOperations
			.find(query, org.springframework.batch.core.repository.persistence.JobInstance.class,
					getCollectionName(COLLECTION_NAME))
			.stream()
			.map(org.springframework.batch.core.repository.persistence.JobInstance::getJobInstanceId)
			.toList();
	}

	public List<JobInstance> findJobInstancesByName(String jobName) {
		Query query = query(where("jobName").is(jobName));
		return this.mongoOperations
			.find(query, org.springframework.batch.core.repository.persistence.JobInstance.class,
					getCollectionName(COLLECTION_NAME))
			.stream()
			.map(this.jobInstanceConverter::toJobInstance)
			.toList();
	}

	@Override
	public JobInstance getLastJobInstance(String jobName) {
		Query query = query(where("jobName").is(jobName));
		Sort.Order sortOrder = Sort.Order.desc("jobInstanceId");
		org.springframework.batch.core.repository.persistence.JobInstance jobInstance = this.mongoOperations.findOne(
				query.with(Sort.by(sortOrder)), org.springframework.batch.core.repository.persistence.JobInstance.class,
				getCollectionName(COLLECTION_NAME));
		return jobInstance != null ? this.jobInstanceConverter.toJobInstance(jobInstance) : null;
	}

	@Override
	public List<String> getJobNames() {
		Query query = new Query().with(Sort.by(Sort.Order.asc("jobName")));
		return this.mongoOperations.findDistinct(query, "jobName", getCollectionName(COLLECTION_NAME), String.class);
	}

	/**
	 * @deprecated since v6.0 and scheduled for removal in v6.2. Use
	 * {@link #getJobInstances(String, int, int)} instead.
	 */
	@SuppressWarnings("removal")
	@Deprecated(forRemoval = true)
	@Override
	public List<JobInstance> findJobInstancesByName(String jobName, int start, int count) {
		return getJobInstances(jobName, start, count);
	}

	/**
	 * @deprecated since 6.1 in favor of {@link #countJobInstances(String)}. Scheduled for
	 * removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	@Override
	public long getJobInstanceCount(String jobName) throws NoSuchJobException {
		if (!getJobNames().contains(jobName)) {
			throw new NoSuchJobException("No job instances were found for job name " + jobName);
		}
		return countJobInstances(jobName);
	}

	/**
	 * @since 6.1
	 */
	@Override
	public long countJobInstances(String jobName) {
		Query query = query(where("jobName").is(jobName));
		return this.mongoOperations.count(query, getCollectionName(COLLECTION_NAME));
	}

	@Override
	public void deleteJobInstance(JobInstance jobInstance) {
		this.mongoOperations.remove(query(where("jobInstanceId").is(jobInstance.getId())),
				getCollectionName(COLLECTION_NAME));
	}

}
