/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.support;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.RepeatContext;

/**
 * Interface for result holder.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 5.0 with no replacement. Scheduled for removal in 7.0.
 */
@Deprecated(since = "5.0", forRemoval = true)
interface ResultHolder {

	/**
	 * Get the result for client from this holder. Does not block if none is available
	 * yet.
	 * @return the result, or null if there is none.
	 */
	@Nullable RepeatStatus getResult();

	/**
	 * Get the error for client from this holder if any. Does not block if none is
	 * available yet.
	 * @return the error, or null if there is none.
	 */
	@Nullable Throwable getError();

	/**
	 * Get the context in which the result evaluation is executing.
	 * @return the context of the result evaluation.
	 */
	RepeatContext getContext();

}