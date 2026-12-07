/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSetFactory;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

/**
 * @author Dave Syer
 *
 */
class DefaultFieldSetFactoryTests {

	private final DefaultFieldSetFactory factory = new DefaultFieldSetFactory();

	@Test
	void testVanillaFieldSet() {
		FieldSet fieldSet = factory.create(new String[] { "foo", "bar" });
		assertEquals("foo", fieldSet.readString(0));
	}

	@Test
	void testVanillaFieldSetWithNames() {
		FieldSet fieldSet = factory.create(new String[] { "1", "bar" }, new String[] { "foo", "bar" });
		assertEquals(1, fieldSet.readInt("foo"));
	}

	@Test
	void testFieldSetWithDateFormat() throws Exception {
		SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
		factory.setDateFormat(format);
		FieldSet fieldSet = factory.create(new String[] { "1999/12/18", "bar" });
		assertEquals(format.parse("1999/12/18"), fieldSet.readDate(0));
	}

	@Test
	void testFieldSetWithNumberFormat() {
		factory.setNumberFormat(NumberFormat.getNumberInstance(Locale.GERMAN));
		FieldSet fieldSet = factory.create(new String[] { "19.991.218", "bar" });
		assertEquals(19991218, fieldSet.readInt(0));
	}

}
