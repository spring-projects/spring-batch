/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Listener interface around the reading of an item.
 *
 * <p>
 * <em>Note: </em> This listener is not designed to throw exceptions. Errors must be
 * handled in the implementation. An exception thrown by one of its methods is not
 * considered as a read failure: it is never subject to the skip or retry policies of a
 * fault-tolerant step and it terminates the step.
 * </p>
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public interface ItemReadListener<T> extends StepListener {

	/**
	 * Called before {@link ItemReader#read()}
	 */
	default void beforeRead() {
	}

	/**
	 * Called after {@link ItemReader#read()}. This method is called only for actual items
	 * (that is, it is not called when the reader returns {@code null}).
	 * @param item returned from read()
	 */
	default void afterRead(T item) {
	}

	/**
	 * Called if an error occurs while trying to read.
	 * @param ex thrown from {@link ItemReader}
	 */
	default void onReadError(Exception ex) {
	}

}
