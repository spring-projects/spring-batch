/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import org.springframework.batch.core.AbstractExceptionTests;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;

/**
 * @author Dave Syer
 *
 */
public class JobExecutionAlreadyRunningExceptionTests extends AbstractExceptionTests {

	@Override
	public Exception getException(String msg) throws Exception {
		return new JobExecutionAlreadyRunningException(msg);
	}

	@Override
	public Exception getException(String msg, Throwable t) throws Exception {
		return new JobExecutionAlreadyRunningException(msg, t);
	}

}
