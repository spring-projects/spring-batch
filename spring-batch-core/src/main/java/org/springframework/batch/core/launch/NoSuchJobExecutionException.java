/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;

/**
 * Checked exception to indicate that a required {@link JobExecution} is not available.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0 with no replacement. Scheduled for removal in 6.2.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class NoSuchJobExecutionException extends JobExecutionException {

	/**
	 * Create an exception with the given message.
	 * @param msg the error message.
	 */
	public NoSuchJobExecutionException(String msg) {
		super(msg);
	}

	/**
	 * @param msg the error message.
	 * @param e the cause of the exception.
	 */
	public NoSuchJobExecutionException(String msg, Throwable e) {
		super(msg, e);
	}

}
