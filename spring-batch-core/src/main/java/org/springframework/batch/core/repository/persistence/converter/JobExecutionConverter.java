/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence.converter;

import java.util.HashSet;
import java.util.Set;

import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.persistence.ExecutionContext;
import org.springframework.batch.core.repository.persistence.ExitStatus;
import org.springframework.batch.core.repository.persistence.JobExecution;
import org.springframework.batch.core.repository.persistence.JobParameter;

/**
 * @author Mahmoud Ben Hassine
 * @author WooSeung Kim
 * @since 5.2.0
 */
public class JobExecutionConverter {

	private final JobParameterConverter jobParameterConverter = new JobParameterConverter();

	private final StepExecutionConverter stepExecutionConverter = new StepExecutionConverter();

	public org.springframework.batch.core.job.JobExecution toJobExecution(JobExecution source,
			JobInstance jobInstance) {
		Set<org.springframework.batch.core.job.parameters.JobParameter<?>> parameters = new HashSet<>();
		source.getJobParameters()
			.forEach(parameter -> parameters.add(this.jobParameterConverter.toJobParameter(parameter)));
		org.springframework.batch.core.job.JobExecution jobExecution = new org.springframework.batch.core.job.JobExecution(
				source.getJobExecutionId(), jobInstance, new JobParameters(parameters));
		// Step executions are attached from the step execution collection by the
		// explorer, as with JDBC. The embedded copy may be stale.
		jobExecution.setStatus(source.getStatus());
		jobExecution.setStartTime(source.getStartTime());
		jobExecution.setCreateTime(source.getCreateTime());
		jobExecution.setEndTime(source.getEndTime());
		jobExecution.setLastUpdated(source.getLastUpdated());
		jobExecution.setExitStatus(new org.springframework.batch.core.ExitStatus(source.getExitStatus().exitCode(),
				source.getExitStatus().exitDescription()));
		jobExecution.setExecutionContext(
				new org.springframework.batch.infrastructure.item.ExecutionContext(source.getExecutionContext().map()));
		return jobExecution;
	}

	public JobExecution fromJobExecution(org.springframework.batch.core.job.JobExecution source) {
		JobExecution jobExecution = new JobExecution();
		jobExecution.setJobExecutionId(source.getId());
		jobExecution.setJobInstanceId(source.getJobInstance().getInstanceId());
		Set<JobParameter<?>> parameters = new HashSet<>();
		source.getJobParameters()
			.parameters()
			.forEach(parameter -> parameters.add(this.jobParameterConverter.fromJobParameter(parameter)));
		jobExecution.setJobParameters(parameters);
		jobExecution.setStepExecutions(
				source.getStepExecutions().stream().map(this.stepExecutionConverter::fromStepExecution).toList());
		jobExecution.setStatus(source.getStatus());
		jobExecution.setStartTime(source.getStartTime());
		jobExecution.setCreateTime(source.getCreateTime());
		jobExecution.setEndTime(source.getEndTime());
		jobExecution.setLastUpdated(source.getLastUpdated());
		jobExecution.setExitStatus(
				new ExitStatus(source.getExitStatus().getExitCode(), source.getExitStatus().getExitDescription()));
		org.springframework.batch.infrastructure.item.ExecutionContext executionContext = source.getExecutionContext();
		jobExecution.setExecutionContext(new ExecutionContext(executionContext.toMap(), executionContext.isDirty()));
		return jobExecution;
	}

}
