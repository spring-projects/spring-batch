/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.support;

import java.util.Collection;

/**
 * Internal interface for extensions of {@link RepeatTemplate}.
 *
 * @author Dave Syer
 *
 */
public interface RepeatInternalState {

	/**
	 * Returns a mutable collection of exceptions that have occurred in the current repeat
	 * context. Clients are expected to mutate this collection.
	 * @return the collection of exceptions being accumulated
	 */
	Collection<Throwable> getThrowables();

}
