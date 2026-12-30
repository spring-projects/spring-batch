/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core;

import org.springframework.batch.core.job.JobExecutionException;

/**
 * @author Dave Syer
 *
 */
public class JobExecutionExceptionTests extends AbstractExceptionTests {

	@Override
	public Exception getException(String msg) throws Exception {
		return new JobExecutionException(msg);
	}

	@Override
	public Exception getException(String msg, Throwable t) throws Exception {
		return new JobExecutionException(msg, t);
	}

}
