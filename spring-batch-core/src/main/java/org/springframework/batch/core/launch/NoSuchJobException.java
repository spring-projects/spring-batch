/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecutionException;

/**
 * Checked exception to indicate that a required {@link Job} is not available.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class NoSuchJobException extends JobExecutionException {

	/**
	 * Create an exception with the given message.
	 * @param msg the error message.
	 */
	public NoSuchJobException(String msg) {
		super(msg);
	}

	/**
	 * @param msg the error message.
	 * @param e the cause of the exception.
	 */
	public NoSuchJobException(String msg, Throwable e) {
		super(msg, e);
	}

}
