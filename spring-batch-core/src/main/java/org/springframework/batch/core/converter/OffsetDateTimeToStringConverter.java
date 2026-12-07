/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link OffsetDateTime} to {@link String}.
 * <p>
 * This converter formats dates according to the
 * {@link DateTimeFormatter#ISO_OFFSET_DATE_TIME} format.
 *
 * @author Eunbin Son
 * @since 6.0.2
 */
public class OffsetDateTimeToStringConverter implements Converter<OffsetDateTime, String> {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

	@Override
	public String convert(OffsetDateTime source) {
		return source.format(FORMATTER);
	}

}
