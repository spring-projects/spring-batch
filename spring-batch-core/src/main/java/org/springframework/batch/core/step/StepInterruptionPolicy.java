/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step;

import org.springframework.batch.core.job.JobInterruptedException;

/**
 * Strategy interface for an interruption policy. This policy allows {@link Step}
 * implementations to check if a job has been interrupted.
 *
 * @author Lucas Ward
 * @author Daegeon Lee
 *
 */
@FunctionalInterface
public interface StepInterruptionPolicy {

	/**
	 * Has the job been interrupted? If so then throw a {@link JobInterruptedException}.
	 * @param stepExecution the current context of the running step.
	 * @throws JobInterruptedException when the job has been interrupted.
	 */
	void checkInterrupted(StepExecution stepExecution) throws JobInterruptedException;

}
