/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalDate;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link LocalDate} to {@link String}.
 * <p>
 * This converter formats dates according to the
 * {@link java.time.format.DateTimeFormatter#ISO_LOCAL_DATE} format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 */
public class LocalDateToStringConverter extends AbstractDateTimeConverter implements Converter<LocalDate, String> {

	@Override
	public String convert(LocalDate source) {
		return source.format(super.localDateFormatter);
	}

}
