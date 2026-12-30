/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.format.DateTimeFormatter;

/**
 * Base class for date/time converters.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0.1
 * @deprecated since 6.1.0 in favor of
 * {@link ConversionServiceFactory#createConversionService()}. Scheduled for removal in
 * 7.0.0.
 */
@Deprecated(since = "6.1.0", forRemoval = true)
class AbstractDateTimeConverter {

	protected DateTimeFormatter instantFormatter = DateTimeFormatter.ISO_INSTANT;

	protected DateTimeFormatter localDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

	protected DateTimeFormatter localTimeFormatter = DateTimeFormatter.ISO_LOCAL_TIME;

	protected DateTimeFormatter localDateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

}
