/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.separator.SimpleRecordSeparatorPolicy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleRecordSeparatorPolicyTests {

	private final SimpleRecordSeparatorPolicy policy = new SimpleRecordSeparatorPolicy();

	@Test
	void testNormalLine() {
		assertTrue(policy.isEndOfRecord("a string"));
	}

	@Test
	void testEmptyLine() {
		assertTrue(policy.isEndOfRecord(""));
	}

	@Test
	void testNullLine() {
		assertTrue(policy.isEndOfRecord(null));
	}

	@Test
	void testPostProcess() {
		String line = "foo\nbar";
		assertEquals(line, policy.postProcess(line));
	}

	@Test
	void testPreProcess() {
		String line = "foo\nbar";
		assertEquals(line, policy.preProcess(line));
	}

}
