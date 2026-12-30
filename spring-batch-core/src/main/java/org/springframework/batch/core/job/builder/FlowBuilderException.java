/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.builder;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.2
 *
 */
public class FlowBuilderException extends RuntimeException {

	public FlowBuilderException(String msg, Exception e) {
		super(msg, e);
	}

	public FlowBuilderException(Exception e) {
		super(e);
	}

	public FlowBuilderException(String msg) {
		super(msg);
	}

}
