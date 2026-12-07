/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration;

import org.springframework.batch.core.AbstractExceptionTests;

/**
 * @author Dave Syer
 *
 */
public class DuplicateJobExceptionTests extends AbstractExceptionTests {

	@Override
	public Exception getException(String msg) throws Exception {
		return new DuplicateJobException(msg);
	}

	@Override
	public Exception getException(String msg, Throwable t) throws Exception {
		return new DuplicateJobException(msg, t);
	}

}
