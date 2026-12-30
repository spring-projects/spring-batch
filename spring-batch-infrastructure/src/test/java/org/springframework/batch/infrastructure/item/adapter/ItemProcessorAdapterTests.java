/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Tests for {@link ItemProcessorAdapter}.
 *
 * @author Dave Syer
 */
@SpringJUnitConfig(locations = "delegating-item-processor.xml")
class ItemProcessorAdapterTests {

	@Autowired
	private ItemProcessorAdapter<Foo, String> processor;

	@Test
	void testProcess() throws Exception {
		Foo item = new Foo(0, "foo", 1);
		assertEquals("foo", processor.process(item));
	}

}
