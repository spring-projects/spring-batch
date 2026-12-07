/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.PassThroughLineMapper;

/**
 * Tests for {@link PassThroughLineMapper}.
 */
class PassThroughLineMapperTests {

	private final PassThroughLineMapper tested = new PassThroughLineMapper();

	@Test
	void testMapLine() throws Exception {
		assertSame("line", tested.mapLine("line", 1));
	}

}
