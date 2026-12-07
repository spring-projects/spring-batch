/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.mockito.Mockito.mock;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Lucas Ward
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 *
 */
class CompositeItemReadListenerTests {

	ItemReadListener<Object> listener;

	CompositeItemReadListener<Object> compositeListener;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() {
		listener = mock();
		compositeListener = new CompositeItemReadListener<>();
		compositeListener.register(listener);
	}

	@Test
	void testBeforeRead() {

		listener.beforeRead();
		compositeListener.beforeRead();
	}

	@Test
	void testAfterRead() {
		Object item = new Object();
		listener.afterRead(item);
		compositeListener.afterRead(item);
	}

	@Test
	void testOnReadError() {

		Exception ex = new Exception();
		listener.onReadError(ex);
		compositeListener.onReadError(ex);
	}

	@Test
	void testSetListeners() {
		compositeListener.setListeners(List.of(listener));
		listener.beforeRead();
		compositeListener.beforeRead();
	}

}
