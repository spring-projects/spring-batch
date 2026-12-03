/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.infrastructure.item.database;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the extraction of the last identifier of a sort key, covering the cases
 * that a database round trip cannot easily reach.
 *
 * @author Jinhui Kim
 */
class JdbcPagingItemReaderLastIdentifierTests {

	@Test
	void unquotedQualifiedKey() {
		assertLastIdentifier("p.id", "id");
	}

	@Test
	void plainKey() {
		assertLastIdentifier("id", "id");
	}

	@Test
	void plainKeyWithOuterSpaces() {
		assertLastIdentifier("  id  ", "id");
	}

	@Test
	void quotedKeyWithOuterSpaces() {
		assertLastIdentifier("  \"A\"  ", "\"A\"");
	}

	@Test
	void quotedKeyContainingDot() {
		assertLastIdentifier("\"a.b\"", "\"a.b\"");
	}

	@Test
	void quotedKeyContainingEscapedQuote() {
		assertLastIdentifier("\"A\"\"B\"", "\"A\"\"B\"");
	}

	@Test
	void quotedQualifierWithUnquotedColumn() {
		assertLastIdentifier("\"t\".id", "id");
	}

	@Test
	void fullyQuotedQualifiedKey() {
		assertLastIdentifier("\"t\".\"A\"", "\"A\"");
	}

	@Test
	void quotedQualifierContainingDot() {
		assertLastIdentifier("\"a.b\".\"A\"", "\"A\"");
	}

	@Test
	void spaceAfterQualifier() {
		assertLastIdentifier("p. \"A\"", "\"A\"");
	}

	@Test
	void quotedKeyContainingSpaces() {
		assertLastIdentifier("\" A \"", "\" A \"");
	}

	private void assertLastIdentifier(String key, String expected) {
		assertEquals(expected, JdbcPagingItemReader.lastIdentifier(key));
	}

}
