/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecutionException;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JobExecutionAlreadyRunningException extends JobExecutionException {

	/**
	 * @param msg the exception message.
	 */
	public JobExecutionAlreadyRunningException(String msg) {
		super(msg);
	}

	/**
	 * @param msg the exception message.
	 * @param cause the cause of the exception.
	 */
	public JobExecutionAlreadyRunningException(String msg, Throwable cause) {
		super(msg, cause);
	}

}
