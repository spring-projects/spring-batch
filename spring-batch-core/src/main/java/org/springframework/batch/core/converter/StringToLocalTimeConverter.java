/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalTime;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link String} to {@link LocalTime}.
 * <p>
 * This converter expects strings in the
 * {@link java.time.format.DateTimeFormatter#ISO_LOCAL_TIME} format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 */
public class StringToLocalTimeConverter extends AbstractDateTimeConverter implements Converter<String, LocalTime> {

	@Override
	public LocalTime convert(String source) {
		return LocalTime.parse(source, super.localTimeFormatter);
	}

}
