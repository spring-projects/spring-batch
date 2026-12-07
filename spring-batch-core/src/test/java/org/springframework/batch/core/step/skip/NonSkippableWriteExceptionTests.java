/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

import org.springframework.batch.core.AbstractExceptionWithCauseTests;

/**
 * @author Dave Syer
 *
 */
public class NonSkippableWriteExceptionTests extends AbstractExceptionWithCauseTests {

	@Override
	public Exception getException(String msg, Throwable e) throws Exception {
		return new NonSkippableWriteException(msg, e);
	}

}
