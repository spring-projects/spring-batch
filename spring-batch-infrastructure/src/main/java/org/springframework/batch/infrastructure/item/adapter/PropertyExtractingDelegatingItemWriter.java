/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.adapter;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

/**
 * Delegates processing to a custom method - extracts property values from item object and
 * uses them as arguments for the delegate method.
 *
 * <p>
 * This writer is thread-safe as long as the delegate <code>ItemWriter</code> is
 * thread-safe.
 * </p>
 *
 * @see ItemWriterAdapter
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class PropertyExtractingDelegatingItemWriter<T> extends AbstractMethodInvokingDelegator<T>
		implements ItemWriter<T> {

	private String[] fieldsUsedAsTargetMethodArguments = new String[0];

	/**
	 * Extracts values from item's fields named in fieldsUsedAsTargetMethodArguments and
	 * passes them as arguments to the delegate method.
	 */
	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		for (T item : items) {

			// helper for extracting property values from a bean
			BeanWrapper beanWrapper = new BeanWrapperImpl(item);

			@Nullable Object[] methodArguments = new Object[fieldsUsedAsTargetMethodArguments.length];

			for (int i = 0; i < fieldsUsedAsTargetMethodArguments.length; i++) {
				methodArguments[i] = beanWrapper.getPropertyValue(fieldsUsedAsTargetMethodArguments[i]);
			}

			invokeDelegateMethodWithArguments(methodArguments);

		}
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		super.afterPropertiesSet();
		Assert.state(!ObjectUtils.isEmpty(fieldsUsedAsTargetMethodArguments),
				"fieldsUsedAsTargetMethodArguments must not be empty");
	}

	/**
	 * @param fieldsUsedAsMethodArguments the values of the these item's fields will be
	 * used as arguments for the delegate method. Nested property values are supported,
	 * e.g. <code>address.city</code>
	 */
	public void setFieldsUsedAsTargetMethodArguments(String[] fieldsUsedAsMethodArguments) {
		this.fieldsUsedAsTargetMethodArguments = fieldsUsedAsMethodArguments.clone();
	}

}
