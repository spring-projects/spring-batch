/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.mockito.Mockito.mock;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Dave Syer
 * @author Will Schipp
 *
 */
class CompositeItemProcessListenerTests {

	private ItemProcessListener<Object, Object> listener;

	private CompositeItemProcessListener<Object, Object> compositeListener;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() {
		listener = mock();
		compositeListener = new CompositeItemProcessListener<>();
		compositeListener.register(listener);
	}

	@Test
	void testBeforeRProcess() {
		Object item = new Object();
		listener.beforeProcess(item);
		compositeListener.beforeProcess(item);
	}

	@Test
	void testAfterRead() {
		Object item = new Object();
		Object result = new Object();
		listener.afterProcess(item, result);
		compositeListener.afterProcess(item, result);
	}

	@Test
	void testOnReadError() {
		Object item = new Object();
		Exception ex = new Exception();
		listener.onProcessError(item, ex);
		compositeListener.onProcessError(item, ex);
	}

	@Test
	void testSetListeners() {
		compositeListener
			.setListeners(Collections.<ItemProcessListener<? super Object, ? super Object>>singletonList(listener));
		listener.beforeProcess(null);
		compositeListener.beforeProcess(null);
	}

}
