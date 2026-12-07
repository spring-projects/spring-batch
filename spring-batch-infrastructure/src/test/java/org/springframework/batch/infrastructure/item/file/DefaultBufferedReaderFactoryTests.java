/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.DefaultBufferedReaderFactory;
import org.springframework.core.io.ByteArrayResource;

/**
 * @author Dave Syer
 *
 */
class DefaultBufferedReaderFactoryTests {

	@Test
	void testCreate() throws Exception {
		DefaultBufferedReaderFactory factory = new DefaultBufferedReaderFactory();
		@SuppressWarnings("resource")
		BufferedReader reader = factory.create(new ByteArrayResource("a\nb\nc".getBytes()), "UTF-8");
		assertEquals("a", reader.readLine());
	}

}
