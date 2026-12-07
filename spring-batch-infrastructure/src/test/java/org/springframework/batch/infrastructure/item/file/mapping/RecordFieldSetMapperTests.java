/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSet;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Mahmoud Ben Hassine
 * @author Seungyong Hong
 * @author Yanming Zhou
 */
class RecordFieldSetMapperTests {

	@Test
	void testMapFieldSet() {
		// given
		RecordFieldSetMapper<Person> recordFieldSetMapper = new RecordFieldSetMapper<>(Person.class);
		FieldSet fieldSet = new DefaultFieldSet(new String[] { "1", "foo" }, new String[] { "id", "name" });

		// when
		Person person = recordFieldSetMapper.mapFieldSet(fieldSet);

		// then
		assertNotNull(person);
		assertEquals(1, person.id());
		assertEquals("foo", person.name());
	}

	@Test
	void testMapFieldSetWhenFieldCountIsIncorrect() {
		// given
		RecordFieldSetMapper<Person> recordFieldSetMapper = new RecordFieldSetMapper<>(Person.class);
		FieldSet fieldSet = new DefaultFieldSet(new String[] { "1" }, new String[] { "id" });

		// when
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> recordFieldSetMapper.mapFieldSet(fieldSet));
		assertEquals("Fields count must be equal to record components count", exception.getMessage());
	}

	@Test
	void testMapFieldSetWhenFieldNamesAreNotSpecified() {
		// given
		RecordFieldSetMapper<Person> recordFieldSetMapper = new RecordFieldSetMapper<>(Person.class);
		FieldSet fieldSet = new DefaultFieldSet(new String[] { "1", "foo" });

		// when
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> recordFieldSetMapper.mapFieldSet(fieldSet));
		assertEquals("Field names must be specified", exception.getMessage());
	}

	@Test
	void testMapFieldSetWhenEmptyRecord() {
		// given
		RecordFieldSetMapper<EmptyRecord> mapper = new RecordFieldSetMapper<>(EmptyRecord.class);
		FieldSet fieldSet = new DefaultFieldSet(new String[0], new String[0]);

		// when
		EmptyRecord empty = mapper.mapFieldSet(fieldSet);

		// then
		assertNotNull(empty);
	}

	@Test
	void testMapFieldSetWhenFieldsMayBeNull() {
		// given
		RecordFieldSetMapper<User> recordFieldSetMapper = new RecordFieldSetMapper<>(User.class);
		FieldSet fieldSet = new DefaultFieldSet(new String[] { "", "foo" }, new String[] { "id", "name" });

		// when
		User user = recordFieldSetMapper.mapFieldSet(fieldSet);
		assertNotNull(user);
		assertNull(user.id());
	}

	record Person(int id, String name) {
	}

	record EmptyRecord() {
	}

	record User(Integer id, String name) {
	}

}
