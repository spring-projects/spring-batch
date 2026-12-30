/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch;

import org.springframework.batch.core.job.JobExecutionException;

/**
 * An exception indicating an illegal attempt to restart a job that was already completed
 * successfully.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JobInstanceAlreadyCompleteException extends JobExecutionException {

	/**
	 * @param string the message
	 */
	public JobInstanceAlreadyCompleteException(String string) {
		super(string);
	}

	/**
	 * @param msg the cause
	 * @param t the message
	 */
	public JobInstanceAlreadyCompleteException(String msg, Throwable t) {
		super(msg, t);
	}

}
