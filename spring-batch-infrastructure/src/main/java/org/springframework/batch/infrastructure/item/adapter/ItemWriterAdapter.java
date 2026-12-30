/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.adapter;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Delegates item processing to a custom method - passes the item as an argument for the
 * delegate method.
 *
 * <p>
 * This adapter is thread-safe as long as the delegate <code>ItemWriter</code> is
 * thread-safe.
 * </p>
 *
 * @see PropertyExtractingDelegatingItemWriter
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class ItemWriterAdapter<T> extends AbstractMethodInvokingDelegator<T> implements ItemWriter<T> {

	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		for (T item : items) {
			invokeDelegateMethodWithArgument(item);
		}
	}

}
