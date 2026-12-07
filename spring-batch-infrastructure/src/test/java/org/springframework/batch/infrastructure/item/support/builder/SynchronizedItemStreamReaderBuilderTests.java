/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.support.AbstractSynchronizedItemStreamReaderTests;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 * @author Dimitrios Liapis
 */
public class SynchronizedItemStreamReaderBuilderTests extends AbstractSynchronizedItemStreamReaderTests {

	@Override
	protected SynchronizedItemStreamReader<Object> createNewSynchronizedItemStreamReader() {
		return new SynchronizedItemStreamReaderBuilder<>().delegate(delegate).build();
	}

	@Test
	void testBuilderDelegateIsNotNull() {
		// given
		final SynchronizedItemStreamReaderBuilder<Object> builder = new SynchronizedItemStreamReaderBuilder<>();

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertEquals("A delegate is required", expectedException.getMessage());
	}

}
