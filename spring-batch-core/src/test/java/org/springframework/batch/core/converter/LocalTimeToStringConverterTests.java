/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.LocalTime;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link LocalTimeToStringConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class LocalTimeToStringConverterTests {

	private final LocalTimeToStringConverter converter = new LocalTimeToStringConverter();

	@Test
	void testConvert() {
		// given
		LocalTime time = LocalTime.NOON;

		// when
		String converted = this.converter.convert(time);

		// then
		Assertions.assertEquals("12:00:00", converted);
	}

}