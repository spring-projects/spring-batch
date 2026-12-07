/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence.converter;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.repository.persistence.ExecutionContext;
import org.springframework.batch.core.repository.persistence.ExitStatus;
import org.springframework.batch.core.repository.persistence.StepExecution;

/**
 * @author Mahmoud Ben Hassine
 * @since 5.2.0
 */
public class StepExecutionConverter {

	public org.springframework.batch.core.step.StepExecution toStepExecution(StepExecution source,
			JobExecution jobExecution) {
		org.springframework.batch.core.step.StepExecution stepExecution = new org.springframework.batch.core.step.StepExecution(
				source.getStepExecutionId(), source.getName(), jobExecution);
		stepExecution.setStatus(source.getStatus());
		stepExecution.setReadCount(source.getReadCount());
		stepExecution.setWriteCount(source.getWriteCount());
		stepExecution.setCommitCount(source.getCommitCount());
		stepExecution.setRollbackCount(source.getRollbackCount());
		stepExecution.setReadSkipCount(source.getReadSkipCount());
		stepExecution.setProcessSkipCount(source.getProcessSkipCount());
		stepExecution.setWriteSkipCount(source.getWriteSkipCount());
		stepExecution.setFilterCount(source.getFilterCount());
		stepExecution.setStartTime(source.getStartTime());
		stepExecution.setCreateTime(source.getCreateTime());
		stepExecution.setEndTime(source.getEndTime());
		stepExecution.setLastUpdated(source.getLastUpdated());
		stepExecution.setExitStatus(new org.springframework.batch.core.ExitStatus(source.getExitStatus().exitCode(),
				source.getExitStatus().exitDescription()));
		stepExecution.setExecutionContext(
				new org.springframework.batch.infrastructure.item.ExecutionContext(source.getExecutionContext().map()));
		if (source.isTerminateOnly()) {
			stepExecution.setTerminateOnly();
		}
		return stepExecution;
	}

	public StepExecution fromStepExecution(org.springframework.batch.core.step.StepExecution source) {
		StepExecution stepExecution = new StepExecution();
		stepExecution.setStepExecutionId(source.getId());
		stepExecution.setJobExecutionId(source.getJobExecution().getId());
		stepExecution.setName(source.getStepName());
		stepExecution.setJobExecutionId(source.getJobExecution().getId());
		stepExecution.setStatus(source.getStatus());
		stepExecution.setReadCount(source.getReadCount());
		stepExecution.setWriteCount(source.getWriteCount());
		stepExecution.setCommitCount(source.getCommitCount());
		stepExecution.setRollbackCount(source.getRollbackCount());
		stepExecution.setReadSkipCount(source.getReadSkipCount());
		stepExecution.setProcessSkipCount(source.getProcessSkipCount());
		stepExecution.setWriteSkipCount(source.getWriteSkipCount());
		stepExecution.setFilterCount(source.getFilterCount());
		stepExecution.setStartTime(source.getStartTime());
		stepExecution.setCreateTime(source.getCreateTime());
		stepExecution.setEndTime(source.getEndTime());
		stepExecution.setLastUpdated(source.getLastUpdated());
		stepExecution.setExitStatus(
				new ExitStatus(source.getExitStatus().getExitCode(), source.getExitStatus().getExitDescription()));
		org.springframework.batch.infrastructure.item.ExecutionContext executionContext = source.getExecutionContext();
		stepExecution.setExecutionContext(new ExecutionContext(executionContext.toMap(), executionContext.isDirty()));
		stepExecution.setTerminateOnly(source.isTerminateOnly());
		return stepExecution;
	}

}
