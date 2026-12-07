/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.core.io.FileSystemResource;

/**
 * Tests for common methods from {@link AbstractFileItemWriter}.
 *
 * @author Elimelec Burghelea
 * @author Mahmoud Ben Hassine
 */
class AbstractFileItemWriterTests {

	@Test
	void testFailedFileDeletionThrowsException() {
		File outputFile = new File("target/data/output.tmp");
		File mocked = Mockito.spy(outputFile);

		TestFileItemWriter writer = new TestFileItemWriter();

		writer.setResource(new FileSystemResource(mocked));
		writer.setShouldDeleteIfEmpty(true);
		writer.setName(writer.getClass().getSimpleName());
		writer.open(new ExecutionContext());

		when(mocked.delete()).thenReturn(false);

		ItemStreamException exception = assertThrows(ItemStreamException.class, writer::close,
				"Expected exception when file deletion fails");

		assertEquals("Failed to delete empty file on close", exception.getMessage(), "Wrong exception message");
		assertNotNull(exception.getCause(), "Exception should have a cause");
	}

	private static class TestFileItemWriter extends AbstractFileItemWriter<String> {

		@Override
		protected String doWrite(Chunk<? extends String> items) {
			return String.join("\n", items);
		}

		@Override
		public void afterPropertiesSet() {

		}

	}

}