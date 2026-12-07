/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.RegexLineTokenizer;

import static org.junit.jupiter.api.Assertions.*;

class RegexLineTokenizerTests {

	private RegexLineTokenizer tokenizer;

	@Test
	void testCapturingGroups() {
		String line = "Liverpool, England: 53d 25m 0s N 3d 0m 0s";
		tokenizer = new RegexLineTokenizer(
				"([a-zA-Z]+), ([a-zA-Z]+): ([0-9]+). ([0-9]+). ([0-9]+). ([A-Z]) ([0-9]+). ([0-9]+). ([0-9]+).");
		List<String> tokens = tokenizer.doTokenize(line);
		assertEquals(9, tokens.size());
		assertEquals("England", tokens.get(1));
		assertEquals("3", tokens.get(6));
	}

	@Test
	void testNonCapturingGroups() {
		String line = "Graham James Edward Miller";
		tokenizer = new RegexLineTokenizer("(.*?)(?: .*)* (.*)");
		List<String> tokens = tokenizer.doTokenize(line);
		assertEquals(2, tokens.size());
		assertEquals("Graham", tokens.get(0));
		assertEquals("Miller", tokens.get(1));
	}

	@Test
	void testNoMatch() {
		tokenizer = new RegexLineTokenizer("([0-9]+).");
		List<String> tokens = tokenizer.doTokenize("noNumber");
		assertEquals(0, tokens.size());
	}

}
