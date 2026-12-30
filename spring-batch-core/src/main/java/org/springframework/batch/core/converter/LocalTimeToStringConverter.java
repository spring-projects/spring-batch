/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link LocalTime} to {@link String}.
 * <p>
 * This converter formats times according to the {@link DateTimeFormatter#ISO_LOCAL_TIME}
 * format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 * @deprecated since 6.1.0 in favor of
 * {@link ConversionServiceFactory#createConversionService()}. Scheduled for removal in
 * 7.0.0.
 */
@Deprecated(since = "6.1.0", forRemoval = true)
public class LocalTimeToStringConverter extends AbstractDateTimeConverter implements Converter<LocalTime, String> {

	@Override
	public String convert(LocalTime source) {
		return source.format(super.localTimeFormatter);
	}

}
