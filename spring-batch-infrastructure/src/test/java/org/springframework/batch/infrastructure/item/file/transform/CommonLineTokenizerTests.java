/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.AbstractLineTokenizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link AbstractLineTokenizer}.
 *
 * @author Robert Kasanicky
 * @author Dave Syer
 */
class CommonLineTokenizerTests {

	/**
	 * Columns names are considered to be specified if they are not <code>null</code> or
	 * empty.
	 */
	@Test
	void testHasNames() {
		AbstractLineTokenizer tokenizer = new AbstractLineTokenizer() {
			@Override
			protected List<String> doTokenize(String line) {
				return null;
			}
		};

		assertFalse(tokenizer.hasNames());

		tokenizer.setNames((String) null);
		assertFalse(tokenizer.hasNames());

		tokenizer.setNames(new ArrayList<String>().toArray(new String[0]));
		assertFalse(tokenizer.hasNames());

		tokenizer.setNames("name1", "name2");
		assertTrue(tokenizer.hasNames());
	}

}
