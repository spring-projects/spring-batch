/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat;

import org.springframework.core.NestedRuntimeException;

public class RepeatException extends NestedRuntimeException {

	public RepeatException(String msg) {
		super(msg);
	}

	public RepeatException(String msg, Throwable t) {
		super(msg, t);
	}

}
