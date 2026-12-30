/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.support;

import java.util.NoSuchElementException;
import java.util.concurrent.BlockingQueue;

import org.springframework.core.task.TaskExecutor;

/**
 * Abstraction for queue of {@link ResultHolder} objects. Acts a bit likeT a
 * {@link BlockingQueue} with the ability to count the number of items it expects to ever
 * hold. When clients schedule an item to be added they call {@link #expect()}, and then
 * collect the result later with {@link #take()}. Result providers in another thread call
 * {@link #put(Object)} to notify the expecting client of a new result.
 *
 * @author Dave Syer
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 * @deprecated since 5.0 with no replacement. Scheduled for removal in 7.0.
 */
@Deprecated(since = "5.0", forRemoval = true)
interface ResultQueue<T> {

	/**
	 * In a manager-worker pattern, the manager calls this method paired with
	 * {@link #take()} to manage the flow of items. Normally a task is submitted for
	 * processing in another thread, at which point the manager uses this method to keep
	 * track of the number of expected results. It has the personality of an counter
	 * increment, rather than a work queue, which is usually managed elsewhere, e.g. by a
	 * {@link TaskExecutor}.<br>
	 * <br>
	 * Implementations may choose to block here, if they need to limit the number or rate
	 * of tasks being submitted.
	 * @throws InterruptedException if the call blocks and is then interrupted.
	 */
	void expect() throws InterruptedException;

	/**
	 * Once it is expecting a result, clients call this method to satisfy the expectation.
	 * In a manager-worker pattern, the workers call this method to deposit the result of
	 * a finished task on the queue for collection.
	 * @param result the result for later collection.
	 * @throws IllegalArgumentException if the queue is not expecting a new result
	 */
	void put(T result) throws IllegalArgumentException;

	/**
	 * Gets the next available result, blocking if there are none yet available.
	 * @return a result previously deposited
	 * @throws NoSuchElementException if there is no result expected
	 * @throws InterruptedException if the operation is interrupted while waiting
	 */
	T take() throws NoSuchElementException, InterruptedException;

	/**
	 * Used by manager thread to verify that there are results available from
	 * {@link #take()} without possibly having to block and wait.
	 * @return true if there are no results available
	 */
	boolean isEmpty();

	/**
	 * Check if any results are expected. Usually used by manager thread to drain queue
	 * when it is finished.
	 * @return true if more results are expected, but possibly not yet available.
	 */
	boolean isExpecting();

}
