/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository.dao;

import java.util.Collection;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.ExecutionContext;

/**
 * DAO interface for persisting and retrieving {@link ExecutionContext}s.
 *
 * @author Robert Kasanicky
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 */
public interface ExecutionContextDao {

	/**
	 * @param jobExecution {@link JobExecution} instance that contains the context.
	 * @return execution context associated with the given jobExecution
	 */
	ExecutionContext getExecutionContext(JobExecution jobExecution);

	/**
	 * @param stepExecution {@link StepExecution} instance that contains the context.
	 * @return execution context associated with the given stepExecution
	 */
	ExecutionContext getExecutionContext(StepExecution stepExecution);

	/**
	 * Persist the execution context associated with the given jobExecution, persistent
	 * entry for the context should not exist yet.
	 * @param jobExecution {@link JobExecution} instance that contains the context.
	 */
	void saveExecutionContext(JobExecution jobExecution);

	/**
	 * Persist the execution context associated with the given stepExecution, persistent
	 * entry for the context should not exist yet.
	 * @param stepExecution {@link StepExecution} instance that contains the context.
	 */
	void saveExecutionContext(StepExecution stepExecution);

	/**
	 * Persist the execution context associated with each stepExecution in a given
	 * collection, persistent entry for the context should not exist yet.
	 * @param stepExecutions a collection of {@link StepExecution}s that contain the
	 * contexts.
	 */
	void saveExecutionContexts(Collection<StepExecution> stepExecutions);

	/**
	 * Persist the updates of execution context associated with the given jobExecution.
	 * Persistent entry should already exist for this context.
	 * @param jobExecution {@link JobExecution} instance that contains the context.
	 */
	void updateExecutionContext(JobExecution jobExecution);

	/**
	 * Persist the updates of execution context associated with the given stepExecution.
	 * Persistent entry should already exist for this context.
	 * @param stepExecution {@link StepExecution} instance that contains the context.
	 */
	void updateExecutionContext(StepExecution stepExecution);

	/**
	 * Delete the execution context of the given {@link JobExecution}.
	 * @param jobExecution {@link JobExecution} that contains the context to delete.
	 * @since 5.0
	 */
	default void deleteExecutionContext(JobExecution jobExecution) {
		throw new UnsupportedOperationException();
	}

	/**
	 * Delete the execution context of the given {@link StepExecution}.
	 * @param stepExecution {@link StepExecution} that contains the context to delete.
	 * @since 5.0
	 */
	default void deleteExecutionContext(StepExecution stepExecution) {
		throw new UnsupportedOperationException();
	}

}
