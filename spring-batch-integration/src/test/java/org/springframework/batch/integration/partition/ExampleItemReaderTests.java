/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.partition;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ExecutionContext;

class ExampleItemReaderTests {

	private final ExampleItemReader reader = new ExampleItemReader();

	@BeforeEach
	@AfterEach
	void ensureFailFlagUnset() {
		ExampleItemReader.fail = false;
	}

	@Test
	void testRead() throws Exception {
		int count = 0;
		while (reader.read() != null) {
			count++;
		}
		assertEquals(8, count);
	}

	@Test
	void testOpen() throws Exception {
		ExecutionContext context = new ExecutionContext();
		for (int i = 0; i < 4; i++) {
			reader.read();
		}
		reader.update(context);
		reader.open(context);
		int count = 0;
		while (reader.read() != null) {
			count++;
		}
		assertEquals(4, count);
	}

	@Test
	void testFailAndRestart() throws Exception {
		ExecutionContext context = new ExecutionContext();
		ExampleItemReader.fail = true;
		for (int i = 0; i < 4; i++) {
			reader.read();
			reader.update(context);
		}
		Exception exception = assertThrows(Exception.class, reader::read);
		assertEquals("Planned failure", exception.getMessage());
		assertFalse(ExampleItemReader.fail);
		reader.open(context);
		int count = 0;
		while (reader.read() != null) {
			count++;
		}
		assertEquals(4, count);
	}

}
