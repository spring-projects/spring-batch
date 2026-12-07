/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

import org.springframework.batch.infrastructure.common.AbstractExceptionTests;
import org.springframework.batch.infrastructure.item.UnexpectedInputException;

class UnexpectedInputExceptionTests extends AbstractExceptionTests {

	@Override
	protected Exception getException(String msg) {
		return new UnexpectedInputException(msg, null);
	}

	@Override
	protected Exception getException(String msg, Throwable t) {
		return new UnexpectedInputException(msg, t);
	}

}
