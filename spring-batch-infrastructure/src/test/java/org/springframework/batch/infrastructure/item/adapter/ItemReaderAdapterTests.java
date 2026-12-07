/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.adapter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.batch.infrastructure.item.sample.FooService;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ItemReaderAdapter}.
 *
 * @author Robert Kasanicky
 */
@SpringJUnitConfig(locations = "delegating-item-provider.xml")
class ItemReaderAdapterTests {

	@Autowired
	private ItemReaderAdapter<Foo> provider;

	@Autowired
	private FooService fooService;

	/*
	 * Regular usage scenario - items are retrieved from the service injected invoker
	 * points to.
	 */
	@Test
	void testNext() throws Exception {
		List<Object> returnedItems = new ArrayList<>();
		Object item;
		while ((item = provider.read()) != null) {
			returnedItems.add(item);
		}

		List<Foo> input = fooService.getGeneratedFoos();
		assertEquals(input.size(), returnedItems.size());
		assertFalse(returnedItems.isEmpty());

		for (int i = 0; i < input.size(); i++) {
			assertSame(input.get(i), returnedItems.get(i));
		}
	}

}
