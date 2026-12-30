/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import org.springframework.batch.core.AbstractExceptionTests;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;

/**
 * @author Dave Syer
 *
 */
public class JobInstanceAlreadyCompleteExceptionTests extends AbstractExceptionTests {

	@Override
	public Exception getException(String msg) throws Exception {
		return new JobInstanceAlreadyCompleteException(msg);
	}

	@Override
	public Exception getException(String msg, Throwable t) throws Exception {
		return new JobInstanceAlreadyCompleteException(msg, t);
	}

}
