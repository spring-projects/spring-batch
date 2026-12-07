/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support.builder;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.support.AbstractSynchronizedItemStreamWriterTests;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Dimitrios Liapis
 *
 */
class SynchronizedItemStreamWriterBuilderTests extends AbstractSynchronizedItemStreamWriterTests {

	@Override
	protected SynchronizedItemStreamWriter<Object> createNewSynchronizedItemStreamWriter() {
		return new SynchronizedItemStreamWriterBuilder<>().delegate(delegate).build();
	}

	@Test
	void testBuilderDelegateIsNotNull() {
		// given
		final SynchronizedItemStreamWriterBuilder<Object> builder = new SynchronizedItemStreamWriterBuilder<>();

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertEquals("A delegate item writer is required", expectedException.getMessage());
	}

}
