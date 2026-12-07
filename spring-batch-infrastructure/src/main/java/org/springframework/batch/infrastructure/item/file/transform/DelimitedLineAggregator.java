/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * A {@link LineAggregator} implementation that converts an object into a delimited list
 * of strings. The default delimiter is a comma. An optional quote value can be set to add
 * surrounding quotes for each element of the list. Default is empty string, which means
 * not quotes.
 *
 * @author Dave Syer
 * @author Glenn Renfro
 */
public class DelimitedLineAggregator<T> extends ExtractorLineAggregator<T> {

	private String delimiter = ",";

	private String quoteCharacter = "";

	/**
	 * Public setter for the delimiter.
	 * @param delimiter the delimiter to set
	 */
	public void setDelimiter(String delimiter) {
		this.delimiter = delimiter;
	}

	/**
	 * Setter for the quote character.
	 * @since 5.1
	 * @param quoteCharacter the quote character to set
	 */
	public void setQuoteCharacter(String quoteCharacter) {
		this.quoteCharacter = quoteCharacter;
	}

	@Override
	public String doAggregate(Object[] fields) {
		return Arrays.stream(fields)
			.map(field -> this.quoteCharacter + field + this.quoteCharacter)
			.collect(Collectors.joining(this.delimiter));
	}

}
