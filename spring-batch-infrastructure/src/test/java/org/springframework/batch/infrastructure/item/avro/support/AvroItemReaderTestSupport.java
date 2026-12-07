/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.avro.support;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.avro.AvroItemReader;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 */
public abstract class AvroItemReaderTestSupport extends AvroTestFixtures {

	protected <T> void verify(AvroItemReader<T> avroItemReader, Chunk<T> actual) throws Exception {

		avroItemReader.open(new ExecutionContext());
		List<T> users = new ArrayList<>();

		T user;
		while ((user = avroItemReader.read()) != null) {
			users.add(user);
		}

		assertThat(users).hasSize(4);
		List<T> actualItems = actual.getItems();
		assertThat(users).containsExactlyInAnyOrder(actualItems.get(0), actualItems.get(1), actualItems.get(2),
				actualItems.get(3));

		avroItemReader.close();
	}

}
