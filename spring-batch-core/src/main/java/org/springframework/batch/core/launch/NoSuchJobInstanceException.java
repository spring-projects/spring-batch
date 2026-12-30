/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.job.JobInstance;

/**
 * Exception that signals that the user requested an operation on a non-existent
 * {@link JobInstance}.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0 with no replacement. Scheduled for removal in 6.2.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class NoSuchJobInstanceException extends JobExecutionException {

	/**
	 * Create an exception with the given message.
	 * @param msg the error message.
	 */
	public NoSuchJobInstanceException(String msg) {
		super(msg);
	}

	/**
	 * @param msg the error message.
	 * @param e the cause of the exception.
	 */
	public NoSuchJobInstanceException(String msg, Throwable e) {
		super(msg, e);
	}

}
