/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Iterator;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ExecutionContext;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Jimmy Praet
 *
 */
class ItemCountingItemStreamItemReaderTests {

	private ItemCountingItemStreamItemReader reader = new ItemCountingItemStreamItemReader();

	@BeforeEach
	void setUp() {
		reader.setName("foo");
	}

	@Test
	void testJumpToItem() throws Exception {
		reader.jumpToItem(2);
		assertEquals(2, reader.getCurrentItemCount());
		reader.read();
		assertEquals(3, reader.getCurrentItemCount());
	}

	@Test
	void testGetCurrentItemCount() throws Exception {
		assertEquals(0, reader.getCurrentItemCount());
		reader.read();
		assertEquals(1, reader.getCurrentItemCount());
	}

	@Test
	void testClose() {
		reader.close();
		assertTrue(reader.closeCalled);
	}

	@Test
	void testOpenWithDefaultName() {
		reader = new ItemCountingItemStreamItemReader();
		reader.open(new ExecutionContext());
		assertTrue(reader.openCalled);
		assertEquals("ItemCountingItemStreamItemReaderTests.ItemCountingItemStreamItemReader.foo",
				reader.getExecutionContextKey("foo"));
	}

	@Test
	void testOpen() {
		reader.open(new ExecutionContext());
		assertTrue(reader.openCalled);
	}

	@Test
	void testReadToEnd() throws Exception {
		reader.read();
		reader.read();
		reader.read();
		assertNull(reader.read());
	}

	@Test
	void testUpdate() throws Exception {
		reader.read();
		ExecutionContext context = new ExecutionContext();
		reader.update(context);
		assertEquals(1, context.size());
		assertEquals(1, context.getInt("foo.read.count"));
	}

	@Test
	void testSetName() throws Exception {
		reader.setName("bar");
		reader.read();
		ExecutionContext context = new ExecutionContext();
		reader.update(context);
		assertEquals(1, context.getInt("bar.read.count"));
	}

	@Test
	void testSetSaveState() throws Exception {
		reader.read();
		ExecutionContext context = new ExecutionContext();
		reader.update(context);
		assertEquals(1, context.size());
	}

	@Test
	void testReadToEndWithMax() throws Exception {
		ExecutionContext context = new ExecutionContext();
		context.putInt("foo.read.count.max", 1);
		reader.open(context);
		reader.read();
		assertNull(reader.read());
	}

	@Test
	void testUpdateWithMax() {
		ExecutionContext context = new ExecutionContext();
		context.putInt("foo.read.count.max", 1);
		reader.open(context);
		reader.update(context);
		assertEquals(2, context.size());
	}

	private static class ItemCountingItemStreamItemReader extends AbstractItemCountingItemStreamItemReader<String> {

		private boolean closeCalled = false;

		private boolean openCalled = false;

		private final Iterator<String> items = Arrays.asList("a", "b", "c").iterator();

		@Override
		protected void doClose() throws Exception {
			closeCalled = true;
		}

		@Override
		protected void doOpen() throws Exception {
			openCalled = true;
		}

		@Override
		protected @Nullable String doRead() throws Exception {
			if (!items.hasNext()) {
				return null;
			}
			return items.next();
		}

	}

}
