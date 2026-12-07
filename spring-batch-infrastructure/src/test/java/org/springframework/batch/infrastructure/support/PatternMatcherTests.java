/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.PatternMatcher;

/**
 * @author Dan Garrette
 * @since 2.0
 */
class PatternMatcherTests {

	private static final Map<String, Integer> map = new HashMap<>();

	static {
		map.put("an*", 3);
		map.put("a*", 2);
		map.put("big*", 4);
	}

	private static final Map<String, Integer> defaultMap = new HashMap<>();

	static {
		defaultMap.put("an", 3);
		defaultMap.put("a", 2);
		defaultMap.put("big*", 4);
		defaultMap.put("big?*", 5);
		defaultMap.put("*", 1);
	}

	@Test
	void testMatchNoWildcardYes() {
		assertTrue(PatternMatcher.match("abc", "abc"));
	}

	@Test
	void testMatchNoWildcardNo() {
		assertFalse(PatternMatcher.match("abc", "ab"));
	}

	@Test
	void testMatchSingleYes() {
		assertTrue(PatternMatcher.match("a?c", "abc"));
	}

	@Test
	void testMatchSingleNo() {
		assertFalse(PatternMatcher.match("a?c", "ab"));
	}

	@Test
	void testMatchSingleWildcardNo() {
		assertTrue(PatternMatcher.match("a?*", "abc"));
	}

	@Test
	void testMatchStarYes() {
		assertTrue(PatternMatcher.match("a*c", "abdegc"));
	}

	@Test
	void testMatchTwoStars() {
		assertTrue(PatternMatcher.match("a*d*", "abcdeg"));
	}

	@Test
	void testMatchPastEnd() {
		assertFalse(PatternMatcher.match("a*de", "abcdeg"));
	}

	@Test
	void testMatchPastEndTwoStars() {
		assertTrue(PatternMatcher.match("a*d*g*", "abcdeg"));
	}

	@Test
	void testMatchStarAtEnd() {
		assertTrue(PatternMatcher.match("ab*", "ab"));
	}

	@Test
	void testMatchStarNo() {
		assertFalse(PatternMatcher.match("a*c", "abdeg"));
	}

	@Test
	void testMatchPrefixSubsumed() {
		assertEquals(2, new PatternMatcher<>(map).match("apple").intValue());
	}

	@Test
	void testMatchPrefixSubsuming() {
		assertEquals(3, new PatternMatcher<>(map).match("animal").intValue());
	}

	@Test
	void testMatchPrefixUnrelated() {
		assertEquals(4, new PatternMatcher<>(map).match("biggest").intValue());
	}

	@Test
	void testMatchPrefixNoMatch() {
		PatternMatcher<Integer> matcher = new PatternMatcher<>(map);
		assertThrows(IllegalStateException.class, () -> matcher.match("bat"));
	}

	@Test
	void testMatchPrefixDefaultValueUnrelated() {
		assertEquals(5, new PatternMatcher<>(defaultMap).match("biggest").intValue());
	}

	@Test
	void testMatchPrefixDefaultValueEmptyString() {
		assertEquals(1, new PatternMatcher<>(defaultMap).match("").intValue());
	}

	@Test
	void testMatchPrefixDefaultValueNoMatch() {
		assertEquals(1, new PatternMatcher<>(defaultMap).match("bat").intValue());
	}

}
