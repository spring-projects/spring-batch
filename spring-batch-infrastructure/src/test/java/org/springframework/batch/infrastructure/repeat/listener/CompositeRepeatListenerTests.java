/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.repeat.listener;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.RepeatListener;
import org.springframework.batch.infrastructure.repeat.context.RepeatContextSupport;
import org.springframework.batch.infrastructure.repeat.listener.CompositeRepeatListener;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class CompositeRepeatListenerTests {

	private final CompositeRepeatListener listener = new CompositeRepeatListener();

	private final RepeatContext context = new RepeatContextSupport(null);

	private final List<Object> list = new ArrayList<>();

	/**
	 * Test method for {@link CompositeRepeatListener#setListeners(RepeatListener[])}.
	 */
	@Test
	void testSetListeners() {
		listener.setListeners(new RepeatListener[] { new RepeatListener() {
			@Override
			public void open(RepeatContext context) {
				list.add("fail");
			}
		}, new RepeatListener() {
			@Override
			public void open(RepeatContext context) {
				list.add("continue");
			}
		} });
		listener.open(context);
		assertEquals(2, list.size());
	}

	/**
	 * Test method for {@link CompositeRepeatListener#register(RepeatListener)}.
	 */
	@Test
	void testSetListener() {
		listener.register(new RepeatListener() {
			@Override
			public void before(RepeatContext context) {
				list.add("fail");
			}
		});
		listener.before(context);
		assertEquals(1, list.size());
	}

	@Test
	void testClose() {
		listener.register(new RepeatListener() {
			@Override
			public void close(RepeatContext context) {
				list.add("foo");
			}
		});
		listener.close(context);
		assertEquals(1, list.size());
	}

	@Test
	void testOnError() {
		listener.register(new RepeatListener() {
			@Override
			public void onError(RepeatContext context, Throwable e) {
				list.add(e);
			}
		});
		listener.onError(context, new RuntimeException("foo"));
		assertEquals(1, list.size());
	}

}
