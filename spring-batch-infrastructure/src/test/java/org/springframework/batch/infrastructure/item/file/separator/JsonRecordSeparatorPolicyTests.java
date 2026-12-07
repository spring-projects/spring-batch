/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.separator;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.separator.JsonRecordSeparatorPolicy;

class JsonRecordSeparatorPolicyTests {

	private final JsonRecordSeparatorPolicy policy = new JsonRecordSeparatorPolicy();

	@Test
	void testIsEndOfRecord() {
		assertFalse(policy.isEndOfRecord("{\"a\":\"b\""));
		assertTrue(policy.isEndOfRecord("{\"a\":\"b\"} "));
	}

	@Test
	void testNestedObject() {
		assertFalse(policy.isEndOfRecord("{\"a\": {\"b\": 2}"));
		assertTrue(policy.isEndOfRecord("{\"a\": {\"b\": 2}} "));
	}

}
