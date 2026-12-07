/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.SimpleResourceSuffixCreator;

/**
 * Tests for {@link SimpleResourceSuffixCreator}.
 */
class SimpleResourceSuffixCreatorTests {

	private final SimpleResourceSuffixCreator tested = new SimpleResourceSuffixCreator();

	@Test
	void testGetSuffix() {
		assertEquals(".0", tested.getSuffix(0));
		assertEquals(".1", tested.getSuffix(1));
		assertEquals(".3463457", tested.getSuffix(3463457));
	}

}
