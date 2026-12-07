/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecutionException;

/**
 * Checked exception that indicates a name clash when registering {@link Job} instances.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class DuplicateJobException extends JobExecutionException {

	/**
	 * Create an exception with the given message.
	 * @param msg error message.
	 */
	public DuplicateJobException(String msg) {
		super(msg);
	}

	/**
	 * Create an exception with the given message and the given exception.
	 * @param msg error message.
	 * @param e instance of {@link Throwable} that is the cause of the exception.
	 */
	public DuplicateJobException(String msg, Throwable e) {
		super(msg, e);
	}

}
