/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import java.util.Formatter;
import java.util.Locale;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * A {@link LineAggregator} implementation which produces a String by aggregating the
 * provided item via the {@link Formatter} syntax.<br>
 *
 * @see Formatter
 * @author Dave Syer
 * @author Stefano Cordio
 */
public class FormatterLineAggregator<T> extends ExtractorLineAggregator<T> {

	private String format;

	/**
	 * Create a new {@link FormatterLineAggregator} with the provided format.
	 * @param format the format to use to aggregate fields
	 * @since 6.0
	 */
	public FormatterLineAggregator(String format) {
		Assert.notNull(format, "Format must not be null");
		this.format = format;
	}

	private Locale locale = Locale.getDefault();

	private int maximumLength = 0;

	private int minimumLength = 0;

	/**
	 * Public setter for the minimum length of the formatted string. If this is not set
	 * the default is to allow any length.
	 * @param minimumLength the minimum length to set
	 */
	public void setMinimumLength(int minimumLength) {
		this.minimumLength = minimumLength;
	}

	/**
	 * Public setter for the maximum length of the formatted string. If this is not set
	 * the default is to allow any length.
	 * @param maximumLength the maximum length to set
	 */
	public void setMaximumLength(int maximumLength) {
		this.maximumLength = maximumLength;
	}

	/**
	 * Set the format string used to aggregate items.
	 * @param format {@link String} containing the format to use.
	 *
	 * @see Formatter
	 */
	public void setFormat(String format) {
		this.format = format;
	}

	/**
	 * Public setter for the locale.
	 * @param locale the locale to set
	 */
	public void setLocale(Locale locale) {
		this.locale = locale;
	}

	@Override
	protected String doAggregate(Object[] fields) {
		String value = String.format(locale, format, fields);

		if (maximumLength > 0) {
			Assert.state(value.length() <= maximumLength, String
				.format("String overflowed in formatter -" + " longer than %d characters: [%s", maximumLength, value));
		}

		if (minimumLength > 0) {
			Assert.state(value.length() >= minimumLength, String.format(
					"String underflowed in formatter -" + " shorter than %d characters: [%s", minimumLength, value));
		}

		return value;
	}

}
