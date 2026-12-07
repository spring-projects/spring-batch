/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.job;

import org.springframework.batch.core.BatchStatus;

/**
 * Exception to indicate the job has been interrupted. The exception state indicated is
 * not normally recoverable by batch application clients, but it is used internally to
 * force a check. The exception is often wrapped in a runtime exception (usually
 * {@link UnexpectedJobExecutionException}) before reaching the client.
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JobInterruptedException extends JobExecutionException {

	private BatchStatus status = BatchStatus.STOPPED;

	/**
	 * Constructor that sets the message for the exception.
	 * @param msg The message for the exception.
	 */
	public JobInterruptedException(String msg) {
		super(msg);
	}

	/**
	 * Constructor that sets the message for the exception.
	 * @param msg The message for the exception.
	 * @param status The desired {@link BatchStatus} of the surrounding execution after
	 * interruption.
	 */
	public JobInterruptedException(String msg, BatchStatus status) {
		super(msg);
		this.status = status;
	}

	/**
	 * The desired status of the surrounding execution after the interruption.
	 * @return the status of the interruption (default STOPPED)
	 */
	public BatchStatus getStatus() {
		return status;
	}

}
