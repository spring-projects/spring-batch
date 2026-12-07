/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support.builder;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemReader;
import org.springframework.batch.infrastructure.item.support.builder.SynchronizedItemReaderBuilder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Test class for {@link SynchronizedItemReaderBuilder}.
 *
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
public class SynchronizedItemReaderBuilderTests {

	@Mock
	private ItemReader<Object> delegate;

	@Test
	void testSynchronizedItemReaderCreation() {
		// when
		SynchronizedItemReader<Object> synchronizedItemReader = new SynchronizedItemReaderBuilder<>()
			.delegate(this.delegate)
			.build();

		// then
		Object delegateField = ReflectionTestUtils.getField(synchronizedItemReader, "delegate");
		Assertions.assertEquals(delegateField, this.delegate);
	}

	@Test
	void testSynchronizedItemReaderCreationWithNullDelegate() {
		// when
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
				() -> new SynchronizedItemReaderBuilder<>().delegate(null).build());

		// then
		Assertions.assertEquals("A delegate is required", exception.getMessage());
	}

}
