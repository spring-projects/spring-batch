/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecutionException;

/**
 * Checked exception to indicate that user asked for a job execution to be resumed when
 * actually it didn't fail.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0 in favor of {@link JobRestartException} with a specific message.
 * Scheduled for removal in 6.2.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class JobExecutionNotFailedException extends JobExecutionException {

	/**
	 * Create an exception with the given message.
	 * @param msg the error message.
	 */
	public JobExecutionNotFailedException(String msg) {
		super(msg);
	}

	/**
	 * @param msg the error message
	 * @param e the cause of the exception
	 */
	public JobExecutionNotFailedException(String msg, Throwable e) {
		super(msg, e);
	}

}
