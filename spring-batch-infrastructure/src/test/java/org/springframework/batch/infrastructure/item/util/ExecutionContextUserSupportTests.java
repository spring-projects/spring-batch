/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.util;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.util.ExecutionContextUserSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link ExecutionContextUserSupport}.
 */
class ExecutionContextUserSupportTests {

	private final ExecutionContextUserSupport tested = new ExecutionContextUserSupport();

	/**
	 * Regular usage scenario - prepends the name (supposed to be unique) to argument.
	 */
	@Test
	void testGetKey() {
		tested.setName("uniqueName");
		assertEquals("uniqueName.key", tested.getKey("key"));
	}

	/**
	 * Exception scenario - name must not be empty.
	 */
	@Test
	void testGetKeyWithNoNameSet() {
		tested.setName("");
		assertThrows(IllegalArgumentException.class, () -> tested.getKey("arbitrary string"));
	}

}
