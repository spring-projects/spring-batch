/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.*;

/**
 * @author Ben Hale
 * @author Dan Garrette
 * @author Dave Syer
 */
class PatternMatchingCompositeLineTokenizerTests {

	private PatternMatchingCompositeLineTokenizer tokenizer;

	@Test
	void testEmptyKeyMatchesAnyLine() {
		Map<String, LineTokenizer> map = new HashMap<>();
		map.put("*", new DelimitedLineTokenizer());
		map.put("foo", line -> null);
		tokenizer = new PatternMatchingCompositeLineTokenizer(map);
		FieldSet fields = tokenizer.tokenize("abc");
		assertEquals(1, fields.getFieldCount());
	}

	@Test
	void testEmptyKeyDoesNotMatchWhenAlternativeAvailable() {

		Map<String, LineTokenizer> map = new LinkedHashMap<>();
		map.put("*", line -> null);
		map.put("foo*", new DelimitedLineTokenizer());
		tokenizer = new PatternMatchingCompositeLineTokenizer(map);
		FieldSet fields = tokenizer.tokenize("foo,bar");
		assertEquals("bar", fields.readString(1));
	}

	@Test
	void testNoMatch() {
		tokenizer = new PatternMatchingCompositeLineTokenizer(
				Collections.singletonMap("foo", new DelimitedLineTokenizer()));
		assertThrows(IllegalStateException.class, () -> tokenizer.tokenize("nomatch"));
	}

	@Test
	void testMatchWithPrefix() {
		tokenizer = new PatternMatchingCompositeLineTokenizer(
				Collections.singletonMap("foo*", line -> new DefaultFieldSet(new String[] { line })));
		FieldSet fields = tokenizer.tokenize("foo bar");
		assertEquals(1, fields.getFieldCount());
		assertEquals("foo bar", fields.readString(0));
	}

}
