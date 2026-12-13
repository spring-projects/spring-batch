/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

import org.jspecify.annotations.Nullable;

/**
 * Strategy interface for providing the data. <br>
 *
 * Implementations are expected to be stateful and will be called multiple times for each
 * batch, with each call to {@link #read()} returning a different value and finally
 * returning <code>null</code> when all input data is exhausted.<br>
 *
 * Implementations <b>might not</b> be thread-safe and clients of a {@link ItemReader} need
 * to be aware that this is the case. To make a non-thread-safe reader safe for use in a
 * multi-threaded step, wrap it in a
 * {@link org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamReader}.<br>
 *
 * A richer interface (e.g. with a look ahead or peek) is not feasible because we need to
 * support transactions in an asynchronous batch.
 *
 * @author Rob Harrop
 * @author Dave Syer
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 * @since 1.0
 */
@FunctionalInterface
public interface ItemReader<T> {

	/**
	 * Reads a piece of input data and advance to the next one. Implementations
	 * <strong>must</strong> return <code>null</code> at the end of the input data set. In
	 * a transactional setting, caller might get the same item twice from successive calls
	 * (or otherwise), if the first call was in a transaction that rolled back.
	 * @throws Exception if an error occurs.
	 * @return T the item to be processed or {@code null} if the data source is exhausted
	 */
	@Nullable T read() throws Exception;

}
