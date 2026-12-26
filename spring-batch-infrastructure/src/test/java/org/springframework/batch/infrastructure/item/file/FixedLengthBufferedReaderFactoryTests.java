/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.FixedLengthTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.IncorrectLineLengthException;
import org.springframework.batch.infrastructure.item.file.transform.Range;
import org.springframework.core.io.ByteArrayResource;

/**
 * @author Daksh Khungla
 */
class FixedLengthBufferedReaderFactoryTests {

	@Test
	void testCreateWithRecordsOfFixedLength() throws Exception {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		factory.setRecordLength(4);
		@SuppressWarnings("resource")
		BufferedReader reader = factory.create(new ByteArrayResource("Sale012016".getBytes(StandardCharsets.UTF_8)), "UTF-8");
		assertEquals("Sale", reader.readLine());
		assertEquals("0120", reader.readLine());
		assertEquals("16", reader.readLine());
		assertNull(reader.readLine());
	}

	@Test
	void testCreateWithRecordLengthGreaterThanContent() throws Exception {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		factory.setRecordLength(10);
		@SuppressWarnings("resource")
		BufferedReader reader = factory.create(new ByteArrayResource("abc".getBytes(StandardCharsets.UTF_8)), "UTF-8");
		assertEquals("abc", reader.readLine());
		assertNull(reader.readLine());
	}

	@Test
	void testMarkReset() throws Exception {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		factory.setRecordLength(2);
		@SuppressWarnings("resource")
		BufferedReader reader = factory.create(new ByteArrayResource("aabbcc".getBytes(StandardCharsets.UTF_8)), "UTF-8");
		assertEquals("aa", reader.readLine());
		reader.mark(16);
		assertEquals("bb", reader.readLine());
		reader.reset();
		assertEquals("bb", reader.readLine());
		assertEquals("cc", reader.readLine());
		assertNull(reader.readLine());
	}

	@Test
	void testCreateWithoutRecordLength() {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		assertThrows(IllegalStateException.class,
				() -> factory.create(new ByteArrayResource("abc".getBytes(StandardCharsets.UTF_8)), "UTF-8"));
	}

	@Test
	void testSetRecordLengthWithZero() {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		assertThrows(IllegalArgumentException.class, () -> factory.setRecordLength(0));
	}

	@Test
	void testReadFileWithoutLineEndings() throws Exception {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		factory.setRecordLength(10);
		FlatFileItemReader<String> reader = new FlatFileItemReaderBuilder<String>().name("fixedLengthReader")
			.resource(new ByteArrayResource("Sale012016Sale022017".getBytes(StandardCharsets.UTF_8)))
			.bufferedReaderFactory(factory)
			.lineTokenizer(new FixedLengthTokenizer(new Range(1, 6), new Range(7, 10)))
			.fieldSetMapper(fieldSet -> fieldSet.readString(0) + ":" + fieldSet.readString(1))
			.build();

		reader.open(new ExecutionContext());
		assertEquals("Sale01:2016", reader.read());
		assertEquals("Sale02:2017", reader.read());
		assertNull(reader.read());
		reader.close();
	}

	@Test
	void testShortFinalRecordIsReportedByTheTokenizer() throws Exception {
		FixedLengthBufferedReaderFactory factory = new FixedLengthBufferedReaderFactory();
		factory.setRecordLength(10);
		@SuppressWarnings("resource")
		BufferedReader reader = factory.create(new ByteArrayResource("Sale012016XYZ".getBytes(StandardCharsets.UTF_8)),
				"UTF-8");
		FixedLengthTokenizer tokenizer = new FixedLengthTokenizer(new Range(1, 6), new Range(7, 10));
		assertEquals("Sale012016", reader.readLine());
		assertThrows(IncorrectLineLengthException.class, () -> tokenizer.tokenize(reader.readLine()));
	}

}
