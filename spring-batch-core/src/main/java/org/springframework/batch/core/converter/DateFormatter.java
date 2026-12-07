/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import org.springframework.format.Formatter;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/**
 * {@link Formatter} implementation for {@link Date}.
 * <p>
 * This formatter parses and prints dates according to the
 * {@link DateTimeFormatter#ISO_INSTANT} format.
 *
 * @author Stefano Cordio
 * @since 6.1.0
 */
class DateFormatter implements Formatter<Date> {

	private final DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;

	@Override
	public Date parse(String text, Locale locale) {
		return Date.from(formatter.parse(text, Instant::from));
	}

	@Override
	public String print(Date object, Locale locale) {
		return formatter.format(object.toInstant());
	}

}
