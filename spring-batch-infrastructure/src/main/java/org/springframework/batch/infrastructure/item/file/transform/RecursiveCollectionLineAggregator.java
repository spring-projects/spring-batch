/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import java.util.Collection;

import org.springframework.util.Assert;

/**
 * An implementation of {@link LineAggregator} that concatenates a collection of items of
 * a common type with a line separator.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class RecursiveCollectionLineAggregator<T> implements LineAggregator<Collection<T>> {

	private String lineSeparator = System.lineSeparator();

	private LineAggregator<T> delegate = new PassThroughLineAggregator<>();

	/**
	 * Public setter for the {@link LineAggregator} to use on single items, that are not
	 * Strings. This can be used to strategise the conversion of collection and array
	 * elements to a String.<br>
	 * @param delegate the line aggregator to set. Defaults to a pass through.
	 */
	public void setDelegate(LineAggregator<T> delegate) {
		this.delegate = delegate;
	}

	/**
	 * Set the line separator to use. Defaults to the System's line separator.
	 * @param lineSeparator the line separator to use. Must not be {@code null}.
	 * @since 5.2
	 */
	public void setLineSeparator(String lineSeparator) {
		Assert.notNull(lineSeparator, "The line separator must not be null");
		this.lineSeparator = lineSeparator;
	}

	@Override
	public String aggregate(Collection<T> items) {
		if (items.isEmpty()) {
			return "";
		}
		StringBuilder builder = new StringBuilder();
		for (T value : items) {
			builder.append(delegate.aggregate(value)).append(lineSeparator);
		}
		return builder.delete(builder.length() - lineSeparator.length(), builder.length()).toString();
	}

}
