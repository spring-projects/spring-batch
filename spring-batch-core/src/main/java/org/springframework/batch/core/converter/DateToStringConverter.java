/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.util.Date;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link java.util.Date} to {@link String}.
 * <p>
 * This converter formats dates according to the
 * {@link java.time.format.DateTimeFormatter#ISO_INSTANT} format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 * @deprecated since 6.1.0 in favor of
 * {@link ConversionServiceFactory#createConversionService()}. Scheduled for removal in
 * 7.0.0.
 */
@Deprecated(since = "6.1.0", forRemoval = true)
public class DateToStringConverter extends AbstractDateTimeConverter implements Converter<Date, String> {

	@Override
	public String convert(Date source) {
		return super.instantFormatter.format(source.toInstant());
	}

}
