/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro;

import java.io.ByteArrayOutputStream;

import org.apache.avro.generic.GenericRecord;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.avro.example.User;
import org.springframework.batch.infrastructure.item.avro.support.AvroItemWriterTestSupport;
import org.springframework.core.io.WritableResource;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 */
class AvroItemWriterTests extends AvroItemWriterTestSupport {

	private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream(2048);

	private final WritableResource output = new OutputStreamResource(outputStream);

	@Test
	void itemWriterForAvroGeneratedClass() throws Exception {

		AvroItemWriter<User> avroItemWriter = new AvroItemWriter<>(this.output, this.schemaResource, User.class);
		avroItemWriter.open(new ExecutionContext());
		avroItemWriter.write(this.avroGeneratedUsers());
		avroItemWriter.close();

		verifyRecordsWithEmbeddedHeader(this.outputStream.toByteArray(), this.avroGeneratedUsers(), User.class);
	}

	@Test
	void itemWriterForGenericRecords() throws Exception {

		AvroItemWriter<GenericRecord> avroItemWriter = new AvroItemWriter<>(this.output,
				this.plainOldUserSchemaResource, GenericRecord.class);

		avroItemWriter.open(new ExecutionContext());
		avroItemWriter.write(this.genericPlainOldUsers());
		avroItemWriter.close();

		verifyRecordsWithEmbeddedHeader(this.outputStream.toByteArray(), this.genericPlainOldUsers(),
				GenericRecord.class);

	}

	@Test
	void itemWriterForPojos() throws Exception {

		AvroItemWriter<PlainOldUser> avroItemWriter = new AvroItemWriter<>(this.output, this.plainOldUserSchemaResource,
				PlainOldUser.class);
		avroItemWriter.open(new ExecutionContext());
		avroItemWriter.write(this.plainOldUsers());
		avroItemWriter.close();

		verifyRecordsWithEmbeddedHeader(this.outputStream.toByteArray(), this.plainOldUsers(), PlainOldUser.class);

	}

	@Test
	void itemWriterWithNoEmbeddedHeaders() throws Exception {

		AvroItemWriter<PlainOldUser> avroItemWriter = new AvroItemWriter<>(this.output, PlainOldUser.class);
		avroItemWriter.open(new ExecutionContext());
		avroItemWriter.write(this.plainOldUsers());
		avroItemWriter.close();

		verifyRecords(this.outputStream.toByteArray(), this.plainOldUsers(), PlainOldUser.class, false);

	}

	@Test
	void shouldFailWitNoOutput() {
		assertThrows(IllegalArgumentException.class,
				() -> new AvroItemWriter<>(null, this.schemaResource, User.class).open(new ExecutionContext()));
	}

	@Test
	void shouldFailWitNoType() {
		assertThrows(IllegalArgumentException.class,
				() -> new AvroItemWriter<>(this.output, this.schemaResource, null).open(new ExecutionContext()));
	}

}
