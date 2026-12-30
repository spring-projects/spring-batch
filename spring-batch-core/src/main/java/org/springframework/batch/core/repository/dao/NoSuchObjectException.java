/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository.dao;

/**
 * This exception identifies that a batch domain object is invalid, which is generally
 * caused by an invalid ID. (An ID which doesn't exist in the database).
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @deprecated as of 6.0 with no replacement. Scheduled for removal in 6.2.
 */
// This exception has no value in the redesigned domain model of v6
@Deprecated(since = "6.0", forRemoval = true)
public class NoSuchObjectException extends RuntimeException {

	private static final long serialVersionUID = 4399621765157283111L;

	public NoSuchObjectException(String message) {
		super(message);
	}

}
