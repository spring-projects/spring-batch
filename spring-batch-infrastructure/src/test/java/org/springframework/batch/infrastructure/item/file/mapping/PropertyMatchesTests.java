/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.PropertyMatches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyMatchesTests {

	@Test
	void testPropertyMatchesWithMaxDistance() {
		String[] matches = PropertyMatches.forProperty("DUCK_SOUP", PropertyBean.class, 2).getPossibleMatches();
		assertEquals(1, matches.length);
	}

	@Test
	void testPropertyMatchesWithDefault() {
		String[] matches = PropertyMatches.forProperty("DUCK_SOUP", PropertyBean.class).getPossibleMatches();
		assertEquals(1, matches.length);
	}

	@Test
	void testBuildErrorMessageNoMatches() {
		String msg = PropertyMatches.forProperty("foo", PropertyBean.class, 2).buildErrorMessage();
		assertTrue(msg.contains("foo"));
	}

	@Test
	void testBuildErrorMessagePossibleMatch() {
		String msg = PropertyMatches.forProperty("DUCKSOUP", PropertyBean.class, 1).buildErrorMessage();
		// the message contains the close match
		assertTrue(msg.contains("duckSoup"));
	}

	@Test
	void testBuildErrorMessageMultiplePossibleMatches() {
		String msg = PropertyMatches.forProperty("DUCKCRAP", PropertyBean.class, 4).buildErrorMessage();
		// the message contains the close matches
		assertTrue(msg.contains("duckSoup"));
		assertTrue(msg.contains("duckPate"));
	}

	@Test
	void testEmptyString() {
		String[] matches = PropertyMatches.forProperty("", PropertyBean.class, 4).getPossibleMatches();
		assertEquals("name", matches[0]);
	}

	private static class BaseBean {

		public void setName(String name) {
		}

	}

	private static class PropertyBean extends BaseBean {

		public void setDuckSoup(String duckSoup) {
		}

		public void setDuckPate(String duckPate) {
		}

		public void setDuckBreast(String duckBreast) {
		}

	}

}
