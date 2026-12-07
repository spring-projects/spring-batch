/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemWriter;

import static org.mockito.Mockito.verify;

/**
 * Test class for {@link SynchronizedItemWriter}.
 *
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
public class SynchronizedItemWriterTests {

	@Mock
	private ItemWriter<Object> delegate;

	@Test
	void testDelegateWriteIsCalled() throws Exception {
		// given
		Chunk<Object> chunk = new Chunk<>();
		SynchronizedItemWriter<Object> synchronizedItemWriter = new SynchronizedItemWriter<>(this.delegate);

		// when
		synchronizedItemWriter.write(chunk);

		// then
		verify(this.delegate).write(chunk);
	}

	@Test
	void testNullDelegate() {
		// when
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
				() -> new SynchronizedItemWriter<>(null));

		// then
		Assertions.assertEquals("The delegate must not be null", exception.getMessage());
	}

}
