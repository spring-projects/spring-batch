/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro.example;

import java.io.File;
import java.io.FileOutputStream;
import org.apache.avro.Schema;
import org.apache.avro.file.DataFileWriter;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.Encoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

/**
 * Used to create test data. See
 * <a href="http://avro.apache.org/docs/1.9.0/gettingstartedjava.html">...</a>
 *
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 */
class AvroTestUtils {

	public static void main(String... args) {
		try {
			createTestDataWithNoEmbeddedSchema();
			createTestData();
		}
		catch (Exception e) {
			// ignored
		}
	}

	static void createTestDataWithNoEmbeddedSchema() throws Exception {

		DatumWriter<User> userDatumWriter = new SpecificDatumWriter<>(User.class);

		FileOutputStream fileOutputStream = new FileOutputStream("user-data-no-schema.avro");

		Encoder encoder = EncoderFactory.get().binaryEncoder(fileOutputStream, null);
		userDatumWriter.write(new User("David", 20, "blue"), encoder);
		userDatumWriter.write(new User("Sue", 4, "red"), encoder);
		userDatumWriter.write(new User("Alana", 13, "yellow"), encoder);
		userDatumWriter.write(new User("Joe", 1, "pink"), encoder);

		encoder.flush();
		fileOutputStream.flush();
		fileOutputStream.close();
	}

	static void createTestData() throws Exception {

		Resource schemaResource = new ClassPathResource(
				"org/springframework/batch/infrastructure/item/avro/user-schema.json");

		DatumWriter<User> userDatumWriter = new SpecificDatumWriter<>(User.class);
		DataFileWriter<User> dataFileWriter = new DataFileWriter<>(userDatumWriter);
		dataFileWriter.create(new Schema.Parser().parse(schemaResource.getInputStream()), new File("users.avro"));
		dataFileWriter.append(new User("David", 20, "blue"));
		dataFileWriter.append(new User("Sue", 4, "red"));
		dataFileWriter.append(new User("Alana", 13, "yellow"));
		dataFileWriter.append(new User("Joe", 1, "pink"));
		dataFileWriter.close();
	}

}
