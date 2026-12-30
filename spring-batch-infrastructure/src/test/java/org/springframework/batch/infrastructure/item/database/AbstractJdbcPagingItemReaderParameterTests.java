/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import java.util.Collections;

import org.junit.jupiter.api.Test;

/**
 * @author Jimmy Praet
 */
abstract class AbstractJdbcPagingItemReaderParameterTests extends AbstractPagingItemReaderParameterTests {

	@Override
	@Test
	void testReadAfterJumpSecondPage() throws Exception {
		executionContext.put(getName() + ".start.after", Collections.<String, Object>singletonMap("ID", 4));
		super.testReadAfterJumpSecondPage();
	}

}
