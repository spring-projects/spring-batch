/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 *
 */
class NoSuchBatchDomainObjectExceptionTests {

	@Test
	void testCreateException() {
		NoSuchObjectException e = new NoSuchObjectException("Foo");
		assertEquals("Foo", e.getMessage());
	}

}
