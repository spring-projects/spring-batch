/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat;

/**
 * The main interface providing access to batch operations. The batch client is the
 * {@link RepeatCallback}, where a single item or record is processed. The batch
 * behaviour, boundary conditions, transactions etc, are dealt with by the
 * {@link RepeatOperations} in such as way that the client does not need to know about
 * them. The client may have access to framework abstractions, like template data sources,
 * but these should work the same whether they are in a batch or not.
 *
 * @author Dave Syer
 * @author Taeik Lim
 *
 */
@FunctionalInterface
public interface RepeatOperations {

	/**
	 * Execute the callback repeatedly, until a decision can be made to complete. The
	 * decision about how many times to execute or when to complete, and what to do in the
	 * case of an error is delegated to a {@link CompletionPolicy}.
	 * @param callback the batch callback.
	 * @return the aggregate of the result of all the callback operations. An indication
	 * of whether the {@link RepeatOperations} can continue processing if this method is
	 * called again.
	 */
	RepeatStatus iterate(RepeatCallback callback) throws RepeatException;

}
