/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.adapter;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemProcessor;

/**
 * Invokes a custom method on a delegate plain old Java object which itself processes an
 * item.
 *
 * @author Dave Syer
 */
public class ItemProcessorAdapter<I, O> extends AbstractMethodInvokingDelegator<O> implements ItemProcessor<I, O> {

	/**
	 * Invoke the delegate method and return the result.
	 *
	 * @see ItemProcessor#process(Object)
	 */
	@Override
	public @Nullable O process(I item) throws Exception {
		return invokeDelegateMethodWithArgument(item);
	}

}
