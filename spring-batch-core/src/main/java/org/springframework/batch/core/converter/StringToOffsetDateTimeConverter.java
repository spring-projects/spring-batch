/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link String} to {@link OffsetDateTime}.
 * <p>
 * This converter expects strings in the {@link DateTimeFormatter#ISO_OFFSET_DATE_TIME}
 * format.
 *
 * @author Eunbin Son
 * @since 6.0.2
 */
public class StringToOffsetDateTimeConverter implements Converter<String, OffsetDateTime> {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

	@Override
	public OffsetDateTime convert(String source) {
		return OffsetDateTime.parse(source, FORMATTER);
	}

}
