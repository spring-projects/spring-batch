/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.adapter;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Invokes a custom method on a delegate plain old Java object which itself provides an
 * item.
 *
 * <p>
 * This adapter is thread-safe as long as the delegate <code>ItemReader</code> is
 * thread-safe.
 * </p>
 *
 * @author Robert Kasanicky
 */
public class ItemReaderAdapter<T> extends AbstractMethodInvokingDelegator<T> implements ItemReader<T> {

	/**
	 * @return return value of the target method.
	 */
	@Override
	public @Nullable T read() throws Exception {
		return invokeDelegateMethod();
	}

}
