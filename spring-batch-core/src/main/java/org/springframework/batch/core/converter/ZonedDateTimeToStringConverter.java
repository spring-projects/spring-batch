/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link ZonedDateTime} to {@link String}.
 * <p>
 * This converter formats dates according to the
 * {@link DateTimeFormatter#ISO_ZONED_DATE_TIME} format.
 *
 * @author Eunbin Son
 * @since 6.0.2
 */
public class ZonedDateTimeToStringConverter implements Converter<ZonedDateTime, String> {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_ZONED_DATE_TIME;

	@Override
	public String convert(ZonedDateTime source) {
		return source.format(FORMATTER);
	}

}
