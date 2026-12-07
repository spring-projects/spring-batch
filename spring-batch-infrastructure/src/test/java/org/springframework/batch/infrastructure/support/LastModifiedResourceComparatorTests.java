/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.LastModifiedResourceComparator;
import org.springframework.core.io.FileSystemResource;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class LastModifiedResourceComparatorTests {

	public static final String FILE_PATH = "src/test/resources/org/springframework/batch/infrastructure/support/existing.txt";

	private final LastModifiedResourceComparator comparator = new LastModifiedResourceComparator();

	@Test
	void testCompareTwoNonExistent() {
		FileSystemResource garbage = new FileSystemResource("garbage");
		FileSystemResource crap = new FileSystemResource("crap");
		assertThrows(IllegalArgumentException.class, () -> comparator.compare(garbage, crap));
	}

	@Test
	void testCompareOneNonExistent() {
		FileSystemResource exists = new FileSystemResource(FILE_PATH);
		FileSystemResource crap = new FileSystemResource("crap");
		assertThrows(IllegalArgumentException.class, () -> comparator.compare(exists, crap));
	}

	@Test
	void testCompareSame() {
		assertEquals(0, comparator.compare(new FileSystemResource(FILE_PATH), new FileSystemResource(FILE_PATH)));
	}

	@Test
	void testCompareNewWithOld() throws IOException {
		File temp = File.createTempFile(getClass().getSimpleName(), ".txt");
		temp.deleteOnExit();
		assertTrue(temp.exists());
		assertEquals(1, comparator.compare(new FileSystemResource(temp), new FileSystemResource(FILE_PATH)));
	}

}
