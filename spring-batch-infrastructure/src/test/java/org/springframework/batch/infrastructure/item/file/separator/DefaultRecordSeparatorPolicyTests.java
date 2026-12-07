/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.separator.DefaultRecordSeparatorPolicy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultRecordSeparatorPolicyTests {

	private final DefaultRecordSeparatorPolicy policy = new DefaultRecordSeparatorPolicy();

	@Test
	void testNormalLine() {
		assertTrue(policy.isEndOfRecord("a string"));
	}

	@Test
	void testQuoteUnterminatedLine() {
		assertFalse(policy.isEndOfRecord("a string\"one"));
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
	void testPreProcessWithQuote() {
		String line = "foo\"bar";
		assertEquals(line + "\n", policy.preProcess(line));
	}

	@Test
	void testPreProcessWithNotDefaultQuote() {
		String line = "foo'bar";
		policy.setQuoteCharacter("'");
		assertEquals(line + "\n", policy.preProcess(line));
	}

	@Test
	void testPreProcessWithoutQuote() {
		String line = "foo";
		assertEquals(line, policy.preProcess(line));
	}

	@Test
	void testContinuationMarkerNotEnd() {
		String line = "foo\\";
		assertFalse(policy.isEndOfRecord(line));
	}

	@Test
	void testNotDefaultContinuationMarkerNotEnd() {
		String line = "foo bar";
		policy.setContinuation("bar");
		assertFalse(policy.isEndOfRecord(line));
	}

	@Test
	void testContinuationMarkerRemoved() {
		String line = "foo\\";
		assertEquals("foo", policy.preProcess(line));
	}

}
