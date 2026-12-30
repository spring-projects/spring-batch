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
 * Test class for {@link StringToLocalDateTimeConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class StringToLocalDateTimeConverterTests {

	private final StringToLocalDateTimeConverter converter = new StringToLocalDateTimeConverter();

	@Test
	void convert() {
		// given
		String dateTime = "1970-01-01T12:00:00";

		// when
		LocalDateTime converted = this.converter.convert(dateTime);

		// then
		Assertions.assertEquals(LocalDateTime.of(LocalDate.EPOCH, LocalTime.NOON), converted);
	}

}