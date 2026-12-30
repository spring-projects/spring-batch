/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link StringToLocalDateConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class StringToLocalDateConverterTests {

	private final StringToLocalDateConverter converter = new StringToLocalDateConverter();

	@Test
	void convert() {
		// given
		String date = "1970-01-01";

		// when
		LocalDate converted = this.converter.convert(date);

		// then
		Assertions.assertEquals(LocalDate.EPOCH, converted);
	}

}