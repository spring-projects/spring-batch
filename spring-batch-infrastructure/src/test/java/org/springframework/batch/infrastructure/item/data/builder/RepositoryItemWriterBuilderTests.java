/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.data.builder;

import java.io.Serializable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.data.repository.CrudRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
class RepositoryItemWriterBuilderTests {

	@Mock
	private TestRepository repository;

	@Test
	void testNullRepository() {
		var builder = new RepositoryItemWriterBuilder<String>().methodName("save");
		Exception exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("repository is required.", exception.getMessage());
	}

	@Test
	void testEmptyMethodName() {
		var builder = new RepositoryItemWriterBuilder<String>().repository(this.repository).methodName("");
		Exception exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("methodName must not be empty.", exception.getMessage());
	}

	@Test
	void testWriteItems() throws Exception {
		RepositoryItemWriter<String> writer = new RepositoryItemWriterBuilder<String>().methodName("save")
			.repository(this.repository)
			.build();

		Chunk<String> items = Chunk.of("foo");

		writer.write(items);

		verify(this.repository).save("foo");
	}

	@Test
	void testWriteItemsTestRepository() throws Exception {
		RepositoryItemWriter<String> writer = new RepositoryItemWriterBuilder<String>().methodName("foo")
			.repository(this.repository)
			.build();

		Chunk<String> items = Chunk.of("foo");

		writer.write(items);

		verify(this.repository).foo("foo");
	}

	@Test
	void testWriteItemsTestRepositoryMethodIs() throws Exception {
		RepositoryItemWriterBuilder.RepositoryMethodReference<TestRepository> repositoryMethodReference = new RepositoryItemWriterBuilder.RepositoryMethodReference<>(
				this.repository);
		repositoryMethodReference.methodIs().foo(null);

		RepositoryItemWriter<String> writer = new RepositoryItemWriterBuilder<String>().methodName("foo")
			.repository(repositoryMethodReference)
			.build();

		Chunk<String> items = Chunk.of("foo");

		writer.write(items);

		verify(this.repository).foo("foo");
	}

	public interface TestRepository extends CrudRepository<String, Serializable> {

		Object foo(String arg1);

	}

}
