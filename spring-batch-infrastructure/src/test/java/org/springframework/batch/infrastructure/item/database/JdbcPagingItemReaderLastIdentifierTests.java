/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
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
