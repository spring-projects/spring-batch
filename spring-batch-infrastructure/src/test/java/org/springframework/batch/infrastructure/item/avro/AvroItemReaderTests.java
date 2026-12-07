/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro;

import org.apache.avro.generic.GenericRecord;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.avro.example.User;
import org.springframework.batch.infrastructure.item.avro.support.AvroItemReaderTestSupport;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author David Turanski
 */
class AvroItemReaderTests extends AvroItemReaderTestSupport {

	@Test
	void readGenericRecordsUsingResources() throws Exception {

		AvroItemReader<GenericRecord> itemReader = new AvroItemReader<>(dataResource, schemaResource);
		itemReader.setName(itemReader.getClass().getSimpleName());
		itemReader.setEmbeddedSchema(false);

		verify(itemReader, genericAvroGeneratedUsers());
	}

	@Test
	void readSpecificUsers() throws Exception {

		AvroItemReader<User> itemReader = new AvroItemReader<>(dataResource, User.class);
		itemReader.setEmbeddedSchema(false);
		itemReader.setName(itemReader.getClass().getSimpleName());

		verify(itemReader, avroGeneratedUsers());
	}

	@Test
	void readSpecificUsersWithEmbeddedSchema() throws Exception {

		AvroItemReader<User> itemReader = new AvroItemReader<>(dataResourceWithSchema, User.class);
		itemReader.setEmbeddedSchema(true);
		itemReader.setName(itemReader.getClass().getSimpleName());

		verify(itemReader, avroGeneratedUsers());
	}

	@Test
	void readPojosWithNoEmbeddedSchema() throws Exception {

		AvroItemReader<PlainOldUser> itemReader = new AvroItemReader<>(plainOldUserDataResource, PlainOldUser.class);
		itemReader.setEmbeddedSchema(false);
		itemReader.setName(itemReader.getClass().getSimpleName());

		verify(itemReader, plainOldUsers());
	}

	@Test
	void dataResourceDoesNotExist() {
		assertThrows(IllegalStateException.class,
				() -> new AvroItemReader<User>(new ClassPathResource("doesnotexist"), schemaResource));
	}

	@Test
	void schemaResourceDoesNotExist() {
		assertThrows(IllegalStateException.class,
				() -> new AvroItemReader<User>(dataResource, new ClassPathResource("doesnotexist")));
	}

}
