/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro.builder;

import org.apache.avro.generic.GenericRecord;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.avro.AvroItemReader;
import org.springframework.batch.infrastructure.item.avro.example.User;
import org.springframework.batch.infrastructure.item.avro.support.AvroItemReaderTestSupport;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author David Turanski
 */
class AvroItemReaderBuilderTests extends AvroItemReaderTestSupport {

	@Test
	void itemReaderWithSchemaResource() throws Exception {

		AvroItemReader<GenericRecord> avroItemReader = new AvroItemReaderBuilder<GenericRecord>().resource(dataResource)
			.embeddedSchema(false)
			.schema(schemaResource)
			.build();

		verify(avroItemReader, genericAvroGeneratedUsers());
	}

	@Test
	void itemReaderWithGeneratedData() throws Exception {
		AvroItemReader<GenericRecord> avroItemReader = new AvroItemReaderBuilder<GenericRecord>()
			.resource(dataResourceWithSchema)
			.schema(schemaResource)
			.build();
		verify(avroItemReader, genericAvroGeneratedUsers());
	}

	@Test
	void itemReaderWithSchemaString() throws Exception {
		AvroItemReader<GenericRecord> avroItemReader = new AvroItemReaderBuilder<GenericRecord>()
			.schema(schemaString(schemaResource))
			.resource(dataResourceWithSchema)
			.build();

		verify(avroItemReader, genericAvroGeneratedUsers());
	}

	@Test
	void itemReaderWithEmbeddedHeader() throws Exception {
		AvroItemReader<User> avroItemReader = new AvroItemReaderBuilder<User>().resource(dataResourceWithSchema)
			.type(User.class)
			.build();
		verify(avroItemReader, avroGeneratedUsers());
	}

	@Test
	void itemReaderForSpecificType() throws Exception {
		AvroItemReader<User> avroItemReader = new AvroItemReaderBuilder<User>().type(User.class)
			.resource(dataResourceWithSchema)
			.build();
		verify(avroItemReader, avroGeneratedUsers());
	}

	@Test
	void itemReaderWithNoSchemaStringShouldFail() {
		assertThrows(IllegalArgumentException.class,
				() -> new AvroItemReaderBuilder<GenericRecord>().schema("").resource(dataResource).build());
	}

	@Test
	void itemReaderWithPartialConfigurationShouldFail() {
		assertThrows(IllegalArgumentException.class,
				() -> new AvroItemReaderBuilder<GenericRecord>().resource(dataResource).build());
	}

	@Test
	void itemReaderWithNoInputsShouldFail() {
		assertThrows(IllegalArgumentException.class,
				() -> new AvroItemReaderBuilder<GenericRecord>().schema(schemaResource).build());
	}

}
