/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data;

import java.io.Serializable;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.data.repository.CrudRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class RepositoryItemWriterTests {

	@Mock
	private CrudRepository<String, Serializable> repository;

	private RepositoryItemWriter<String> writer;

	@BeforeEach
	void setUp() {
		writer = new RepositoryItemWriter<>(repository);
		writer.setMethodName("save");
	}

	@Test
	void testInvalidEmptyMethodName() {
		writer.setMethodName("");

		Exception exception = assertThrows(IllegalStateException.class, writer::afterPropertiesSet);
		assertEquals("methodName must not be empty.", exception.getMessage());
	}

	@Test
	void testWriteNoItems() throws Exception {
		writer.write(new Chunk<>());

		verifyNoInteractions(repository);
	}

	@Test
	void testWriteItems() throws Exception {
		Chunk<String> items = Chunk.of("foo");

		writer.write(items);

		verify(repository).save("foo");
		verify(repository, never()).saveAll(items);
	}

	@Test
	void testWriteItemsWithDefaultMethodName() throws Exception {
		Chunk<String> items = Chunk.of("foo");

		writer.setMethodName(null);
		writer.write(items);

		verify(repository).saveAll(items);
	}

	@Test
	void testWriteItemsWithIterableAcceptingMethodName() throws Exception {
		Chunk<String> items = Chunk.of("foo", "bar");

		writer.setMethodName("saveAll");
		writer.afterPropertiesSet();
		writer.write(items);

		verify(repository, times(1)).saveAll(items.getItems());
	}

}
