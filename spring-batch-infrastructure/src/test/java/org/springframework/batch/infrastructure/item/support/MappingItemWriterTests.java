/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.function.Function;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * @author Stefano Cordio
 */
class MappingItemWriterTests {

	@Test
	void testWithMapperAcceptingItemSuperclass() throws Exception {
		// given
		Function<Entity, String> mapper = Entity::name;
		ItemWriter<String> downstream = mock();
		MappingItemWriter<Person, String> underTest = new MappingItemWriter<>(mapper, downstream);

		// when
		underTest.write(Chunk.of(new Person("Foo", 42)));

		// then
		verify(downstream).write(Chunk.of("Foo"));
	}

	@Test
	void testWithMapperProducingMappedItemSubclass() throws Exception {
		// given
		Function<Person, String> mapper = Person::name;
		ItemWriter<CharSequence> downstream = mock();
		MappingItemWriter<Person, CharSequence> underTest = new MappingItemWriter<>(mapper, downstream);

		// when
		underTest.write(Chunk.of(new Person("Foo", 42)));

		// then
		verify(downstream).write(Chunk.of("Foo"));
	}

	@Test
	void testWithDownstreamAcceptingMappedItemSuperclass() throws Exception {
		// given
		Function<Person, String> mapper = Person::name;
		ItemWriter<CharSequence> downstream = mock();
		MappingItemWriter<Person, String> underTest = new MappingItemWriter<>(mapper, downstream);

		// when
		underTest.write(Chunk.of(new Person("Foo", 42)));

		// then
		verify(downstream).write(Chunk.of("Foo"));
	}

	@Test
	void testWithDownstreamNotImplementingItemStream() {
		// given
		ExecutionContext executionContext = mock();
		ItemWriter<Object> downstream = mock();
		MappingItemWriter<Object, Object> underTest = new MappingItemWriter<>(Function.identity(), downstream);

		// when
		underTest.open(executionContext);
		underTest.update(executionContext);
		underTest.close();

		// then
		verifyNoInteractions(downstream);
	}

	@Test
	void testWithDownstreamImplementingItemStream() {
		// given
		ExecutionContext executionContext = mock();
		ItemStreamWriter<Object> downstream = mock();
		MappingItemWriter<Object, Object> underTest = new MappingItemWriter<>(Function.identity(), downstream);

		// when
		underTest.open(executionContext);
		underTest.update(executionContext);
		underTest.close();

		// then
		InOrder inOrder = inOrder(downstream);
		inOrder.verify(downstream).open(executionContext);
		inOrder.verify(downstream).update(executionContext);
		inOrder.verify(downstream).close();
	}

	private interface Entity {

		String name();

	}

	private record Person(String name, int age) implements Entity {
	}

}
