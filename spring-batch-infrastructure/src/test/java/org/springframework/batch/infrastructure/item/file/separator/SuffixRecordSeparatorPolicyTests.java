/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.separator.SuffixRecordSeparatorPolicy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuffixRecordSeparatorPolicyTests {

	private static final String LINE = "a string";

	private final SuffixRecordSeparatorPolicy policy = new SuffixRecordSeparatorPolicy();

	@Test
	void testNormalLine() {
		assertFalse(policy.isEndOfRecord(LINE));
	}

	@Test
	void testNormalLineWithDefaultSuffix() {
		assertTrue(policy.isEndOfRecord(LINE + SuffixRecordSeparatorPolicy.DEFAULT_SUFFIX));
	}

	@Test
	void testNormalLineWithNonDefaultSuffix() {
		policy.setSuffix(":foo");
		assertTrue(policy.isEndOfRecord(LINE + ":foo"));
	}

	@Test
	void testNormalLineWithDefaultSuffixAndWhitespace() {
		assertTrue(policy.isEndOfRecord(LINE + SuffixRecordSeparatorPolicy.DEFAULT_SUFFIX + "  "));
	}

	@Test
	void testNormalLineWithDefaultSuffixWithIgnoreWhitespace() {
		policy.setIgnoreWhitespace(false);
		assertFalse(policy.isEndOfRecord(LINE + SuffixRecordSeparatorPolicy.DEFAULT_SUFFIX + "  "));
	}

	@Test
	void testEmptyLine() {
		assertFalse(policy.isEndOfRecord(""));
	}

	@Test
	void testPostProcessSunnyDay() {
		String line = LINE;
		String record = line + SuffixRecordSeparatorPolicy.DEFAULT_SUFFIX;
		assertEquals(line, policy.postProcess(record));
	}

}
