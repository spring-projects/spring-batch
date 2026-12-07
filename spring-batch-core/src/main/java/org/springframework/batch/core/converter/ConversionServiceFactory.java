/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import org.springframework.core.convert.support.ConfigurableConversionService;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.format.support.FormattingConversionService;

import java.util.Date;

/**
 * Factory for the creation of {@link ConfigurableConversionService} instances,
 * appropriately configured for Spring Batch use cases.
 *
 * @author Stefano Cordio
 * @since 6.1
 */
public final class ConversionServiceFactory {

	private ConversionServiceFactory() {
		// nothing to instantiate
	}

	/**
	 * Create a {@link ConfigurableConversionService}.
	 * @return a {@link ConfigurableConversionService} instance
	 */
	public static ConfigurableConversionService createConversionService() {
		FormattingConversionService conversionService = new DefaultFormattingConversionService();
		conversionService.addFormatterForFieldType(Date.class, new DateFormatter());

		DateTimeFormatterRegistrar dateTimeFormatterRegistrar = new DateTimeFormatterRegistrar();
		dateTimeFormatterRegistrar.setUseIsoFormat(true);
		dateTimeFormatterRegistrar.registerFormatters(conversionService);

		return conversionService;
	}

}
