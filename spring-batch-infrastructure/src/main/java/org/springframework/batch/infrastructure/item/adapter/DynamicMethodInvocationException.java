/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.adapter;

import org.springframework.util.MethodInvoker;

/**
 * Indicates an error has been encountered while trying to dynamically invoke a method
 * e.g. using {@link MethodInvoker}.
 * <p>
 * The exception should be caused by a failed invocation of a method, it shouldn't be used
 * to wrap an exception thrown by successfully invoked method.
 *
 * @author Robert Kasanicky
 */
public class DynamicMethodInvocationException extends RuntimeException {

	// generated value
	private static final long serialVersionUID = -6056786139731564040L;

	public DynamicMethodInvocationException(Throwable cause) {
		super(cause);
	}

	public DynamicMethodInvocationException(String message, Throwable cause) {
		super(message, cause);
	}

}
