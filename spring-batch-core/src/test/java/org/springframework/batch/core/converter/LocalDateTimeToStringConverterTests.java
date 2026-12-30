/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link LocalDateTimeToStringConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class LocalDateTimeToStringConverterTests {

	private final LocalDateTimeToStringConverter converter = new LocalDateTimeToStringConverter();

	@Test
	void testConvert() {
		// given
		LocalDateTime localDateTime = LocalDateTime.of(LocalDate.EPOCH, LocalTime.NOON);

		// when
		String converted = this.converter.convert(localDateTime);

		// then
		Assertions.assertEquals("1970-01-01T12:00:00", converted);
	}

}