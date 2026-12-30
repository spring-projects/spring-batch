/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

/**
 * Convenience wrapper for a checked exception so that it can cause a rollback and be
 * extracted afterwards.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class UncheckedTransactionException extends RuntimeException {

	public UncheckedTransactionException(Exception e) {
		super(e);
	}

}
