/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat;

import org.springframework.batch.infrastructure.common.AbstractExceptionTests;
import org.springframework.batch.infrastructure.repeat.RepeatException;

class RepeatExceptionTests extends AbstractExceptionTests {

	@Override
	protected Exception getException(String msg) {
		return new RepeatException(msg);
	}

	@Override
	protected Exception getException(String msg, Throwable t) {
		return new RepeatException(msg, t);
	}

}
