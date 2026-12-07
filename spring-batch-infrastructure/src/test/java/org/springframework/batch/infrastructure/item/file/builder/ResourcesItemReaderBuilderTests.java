/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.builder;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.file.ResourcesItemReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Sanghyuk Jung
 */
class ResourcesItemReaderBuilderTests {

	@Test
	void testResources() throws Exception {
		Resource resource1 = new ByteArrayResource("foo".getBytes());
		Resource resource2 = new ByteArrayResource("bar".getBytes());

		ResourcesItemReader reader = new ResourcesItemReaderBuilder().resources(resource1, resource2)
			.name("resourcesReader")
			.build();

		reader.open(new ExecutionContext());
		assertEquals(resource1, reader.read());
		assertEquals(resource2, reader.read());
		assertNull(reader.read());
		reader.close();
	}

	@Test
	void testResourcesFromLocationPattern() throws Exception {
		String basePath = new ClassPathResource("", this.getClass()).getFile().getPath();

		ResourcesItemReader reader = new ResourcesItemReaderBuilder().resources("file:" + basePath + "/resource?.txt")
			.name("resourcesReader")
			.build();

		reader.open(new ExecutionContext());
		Set<String> fileNames = new HashSet<>();
		for (Resource resource = reader.read(); resource != null; resource = reader.read()) {
			fileNames.add(resource.getFilename());
		}
		assertEquals(Set.of("resource1.txt", "resource2.txt"), fileNames);
		reader.close();
	}

	@Test
	void testName() throws Exception {
		ResourcesItemReader reader = new ResourcesItemReaderBuilder().resources(new ByteArrayResource("foo".getBytes()))
			.name("fooReader")
			.build();

		reader.open(new ExecutionContext());
		reader.read();
		ExecutionContext executionContext = new ExecutionContext();
		reader.update(executionContext);
		assertEquals(1, executionContext.getInt("fooReader.COUNT"));
		reader.close();
	}

	@Test
	void testMissingResources() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new ResourcesItemReaderBuilder().build());
		assertEquals("resources array is required.", exception.getMessage());
	}

}
