/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecutionException;

/**
 * Checked exception indicating that a JobExecution that is not currently running has been
 * requested to stop.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.0
 */
public class JobExecutionNotRunningException extends JobExecutionException {

	/**
	 * Create a {@link JobExecutionNotRunningException} with a message.
	 * @param msg the message to signal cause of failure with details about the job
	 * execution
	 */
	public JobExecutionNotRunningException(String msg) {
		super(msg);
	}

}
