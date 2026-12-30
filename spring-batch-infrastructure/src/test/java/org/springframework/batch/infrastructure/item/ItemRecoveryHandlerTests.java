/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

import org.junit.jupiter.api.Test;
import org.springframework.retry.interceptor.MethodInvocationRecoverer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ItemRecoveryHandlerTests {

	private final MethodInvocationRecoverer<String> recoverer = (data, cause) -> null;

	@Test
	void testRecover() {
		assertDoesNotThrow(() -> recoverer.recover(new Object[] { "foo" }, null));
	}

}
