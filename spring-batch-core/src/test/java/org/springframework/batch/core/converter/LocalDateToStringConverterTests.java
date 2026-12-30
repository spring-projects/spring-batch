/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link LocalDateToStringConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class LocalDateToStringConverterTests {

	private final LocalDateToStringConverter converter = new LocalDateToStringConverter();

	@Test
	void testConvert() {
		// given
		LocalDate date = LocalDate.EPOCH;

		// when
		String converted = this.converter.convert(date);

		// then
		Assertions.assertEquals("1970-01-01", converted);
	}

}