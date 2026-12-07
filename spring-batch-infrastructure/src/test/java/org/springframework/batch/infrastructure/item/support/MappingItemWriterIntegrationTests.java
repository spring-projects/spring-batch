/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Stefano Cordio
 */
class MappingItemWriterIntegrationTests {

	@Test
	void testWithCompositeItemWriter() throws Exception {
		// given
		record Person(String name, int age) {
		}

		ListItemWriter<String> nameItemWriter = new ListItemWriter<>();
		ListItemWriter<Integer> ageItemWriter = new ListItemWriter<>();

		ItemWriter<Person> underTest = new CompositeItemWriter<>(List.of( //
				new MappingItemWriter<>(Person::name, nameItemWriter), //
				new MappingItemWriter<>(Person::age, ageItemWriter)));

		// when
		underTest.write(Chunk.of(new Person("Foo", 42), new Person("Bar", 24)));
		underTest.write(Chunk.of(new Person("Baz", 21), new Person("Qux", 12)));

		// then
		assertThat(nameItemWriter.getWrittenItems()).containsExactly("Foo", "Bar", "Baz", "Qux");
		assertThat(ageItemWriter.getWrittenItems()).containsExactly(42, 24, 21, 12);
	}

}
