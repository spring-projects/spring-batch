/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

/**
 * This is a field extractor for a java bean. Given an array of property names, it will
 * reflectively call getters on the item and return an array of all the values.
 *
 * @author Dan Garrette
 * @since 2.0
 */
public class BeanWrapperFieldExtractor<T> implements FieldExtractor<T> {

	private String[] names;

	/**
	 * Create a new {@link BeanWrapperFieldExtractor} with the provided field names.
	 * @param names field names to be extracted by the {@link #extract(Object)} method.
	 * @since 6.0
	 */
	public BeanWrapperFieldExtractor(String... names) {
		this.names = names;
	}

	/**
	 * @param names field names to be extracted by the {@link #extract(Object)} method.
	 */
	public void setNames(String[] names) {
		Assert.notNull(names, "Names must be non-null");
		this.names = names.clone();
	}

	@Override
	public Object[] extract(T item) {
		List<@Nullable Object> values = new ArrayList<>();

		BeanWrapper bw = new BeanWrapperImpl(item);
		for (String propertyName : this.names) {
			values.add(bw.getPropertyValue(propertyName));
		}
		return values.toArray();
	}

}
