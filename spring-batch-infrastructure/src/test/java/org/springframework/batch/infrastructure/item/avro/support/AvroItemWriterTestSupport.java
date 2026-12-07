/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro.support;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.Chunk;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.avro.AvroItemReader;
import org.springframework.batch.infrastructure.item.avro.builder.AvroItemReaderBuilder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 */
public abstract class AvroItemWriterTestSupport extends AvroTestFixtures {

	/*
	 * This item reader configured for Specific Avro types.
	 */
	protected <T> void verifyRecords(byte[] bytes, Chunk<T> actual, Class<T> clazz, boolean embeddedSchema)
			throws Exception {
		doVerify(bytes, clazz, actual, embeddedSchema);
	}

	protected <T> void verifyRecordsWithEmbeddedHeader(byte[] bytes, Chunk<T> actual, Class<T> clazz) throws Exception {
		doVerify(bytes, clazz, actual, true);
	}

	private <T> void doVerify(byte[] bytes, Class<T> clazz, Chunk<T> actual, boolean embeddedSchema) throws Exception {
		AvroItemReader<T> avroItemReader = new AvroItemReaderBuilder<T>().type(clazz)
			.resource(new ByteArrayResource(bytes))
			.embeddedSchema(embeddedSchema)
			.build();

		avroItemReader.open(new ExecutionContext());

		List<T> records = new ArrayList<>();
		T record;
		while ((record = avroItemReader.read()) != null) {
			records.add(record);
		}
		assertThat(records).hasSize(4);
		List<T> actualItems = actual.getItems();
		assertThat(records).containsExactlyInAnyOrder(actualItems.get(0), actualItems.get(1), actualItems.get(2),
				actualItems.get(3));
	}

	protected static class OutputStreamResource implements WritableResource {

		final private OutputStream outputStream;

		public OutputStreamResource(OutputStream outputStream) {
			this.outputStream = outputStream;
		}

		@Override
		public OutputStream getOutputStream() throws IOException {
			return this.outputStream;
		}

		@Override
		public boolean exists() {
			return true;
		}

		@Override
		public @Nullable URL getURL() throws IOException {
			return null;
		}

		@Override
		public @Nullable URI getURI() throws IOException {
			return null;
		}

		@Override
		public @Nullable File getFile() throws IOException {
			return null;
		}

		@Override
		public long contentLength() throws IOException {
			return 0;
		}

		@Override
		public long lastModified() throws IOException {
			return 0;
		}

		@Override
		public @Nullable Resource createRelative(String relativePath) throws IOException {
			return null;
		}

		@Override
		public @Nullable String getFilename() {
			return null;
		}

		@Override
		public String getDescription() {
			return "Output stream resource";
		}

		@Override
		public @Nullable InputStream getInputStream() throws IOException {
			return null;
		}

	}

}
