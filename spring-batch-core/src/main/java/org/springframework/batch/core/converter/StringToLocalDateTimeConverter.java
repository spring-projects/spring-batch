/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalDateTime;

import org.springframework.core.convert.converter.Converter;

/**
 * {@link Converter} implementation from {@link String} to {@link LocalDateTime}.
 * <p>
 * This converter expects strings in the
 * {@link java.time.format.DateTimeFormatter#ISO_LOCAL_DATE_TIME} format.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 * @deprecated since 6.1.0 in favor of
 * {@link ConversionServiceFactory#createConversionService()}. Scheduled for removal in
 * 7.0.0.
 */
@Deprecated(since = "6.1.0", forRemoval = true)
public class StringToLocalDateTimeConverter extends AbstractDateTimeConverter
		implements Converter<String, LocalDateTime> {

	@Override
	public LocalDateTime convert(String source) {
		return LocalDateTime.parse(source, super.localDateTimeFormatter);
	}

}
