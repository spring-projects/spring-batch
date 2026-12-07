/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;

import static org.mockito.Mockito.mock;

/**
 * @author Lucas Ward
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 *
 */
class CompositeItemWriteListenerTests {

	ItemWriteListener<Object> listener;

	CompositeItemWriteListener<Object> compositeListener;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() {
		listener = mock();
		compositeListener = new CompositeItemWriteListener<>();
		compositeListener.register(listener);
	}

	@Test
	void testBeforeWrite() {
		Chunk<Object> item = Chunk.of(new Object());
		listener.beforeWrite(item);
		compositeListener.beforeWrite(item);
	}

	@Test
	void testAfterWrite() {
		Chunk<Object> item = Chunk.of(new Object());
		listener.afterWrite(item);
		compositeListener.afterWrite(item);
	}

	@Test
	void testOnWriteError() {
		Chunk<Object> item = Chunk.of(new Object());
		Exception ex = new Exception();
		listener.onWriteError(ex, item);
		compositeListener.onWriteError(ex, item);
	}

	@Test
	void testSetListeners() {
		compositeListener.setListeners(List.of(listener));
		Chunk<Object> item = Chunk.of(new Object());
		listener.beforeWrite(item);
		compositeListener.beforeWrite(item);
	}

}
