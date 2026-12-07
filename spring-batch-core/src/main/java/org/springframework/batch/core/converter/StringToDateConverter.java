/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.Instant;
import java.util.Date;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link String} to {@link java.util.Date}.
 * <p>
 * This converter expects strings in the
 * {@link java.time.format.DateTimeFormatter#ISO_INSTANT} format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 */
public class StringToDateConverter extends AbstractDateTimeConverter implements Converter<String, Date> {

	@Override
	public Date convert(String source) {
		return Date.from(super.instantFormatter.parse(source, Instant::from));
	}

}
