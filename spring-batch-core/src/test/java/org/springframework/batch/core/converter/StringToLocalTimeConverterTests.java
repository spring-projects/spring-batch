/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalTime;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link StringToLocalTimeConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class StringToLocalTimeConverterTests {

	private final StringToLocalTimeConverter converter = new StringToLocalTimeConverter();

	@Test
	void convert() {
		// given
		String time = "12:00:00";

		// when
		LocalTime converted = this.converter.convert(time);

		// then
		Assertions.assertEquals(LocalTime.NOON, converted);
	}

}