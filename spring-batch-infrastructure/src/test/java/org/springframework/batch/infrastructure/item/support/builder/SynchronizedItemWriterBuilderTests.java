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

import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemWriter;
import org.springframework.batch.infrastructure.item.support.builder.SynchronizedItemWriterBuilder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Test class for {@link SynchronizedItemWriterBuilder}.
 *
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
public class SynchronizedItemWriterBuilderTests {

	@Mock
	private ItemWriter<Object> delegate;

	@Test
	void testSynchronizedItemWriterCreation() {
		// when
		SynchronizedItemWriter<Object> synchronizedItemWriter = new SynchronizedItemWriterBuilder<>()
			.delegate(this.delegate)
			.build();

		// then
		Object delegateField = ReflectionTestUtils.getField(synchronizedItemWriter, "delegate");
		Assertions.assertEquals(delegateField, this.delegate);
	}

	@Test
	void testSynchronizedItemWriterCreationWithNullDelegate() {
		// when
		IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
				() -> new SynchronizedItemWriterBuilder<>().delegate(null).build());

		// then
		Assertions.assertEquals("A delegate is required", exception.getMessage());
	}

}
