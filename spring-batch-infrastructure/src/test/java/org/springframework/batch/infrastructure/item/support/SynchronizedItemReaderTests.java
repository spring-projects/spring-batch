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

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemReader;

import static org.mockito.Mockito.verify;

/**
 * Test class for {@link SynchronizedItemReader}.
 *
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
public class SynchronizedItemReaderTests {

	@Mock
	private ItemReader<Object> delegate;

	@Test
	void testDelegateReadIsCalled() throws Exception {
		// given
		SynchronizedItemReader<Object> synchronizedItemReader = new SynchronizedItemReader<>(this.delegate);

		// when
		synchronizedItemReader.read();

		// then
		verify(this.delegate).read();
	}

	@Test
	void testNullDelegate() {
		// when
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
				() -> new SynchronizedItemReader<>(null));

		// then
		Assertions.assertEquals("The delegate must not be null", exception.getMessage());
	}

}
