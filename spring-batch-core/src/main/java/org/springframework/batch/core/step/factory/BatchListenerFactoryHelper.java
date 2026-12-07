/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.factory;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.core.listener.StepListener;

/**
 * Package private helper for step factory beans.
 *
 * @author Dave Syer
 * @deprecated Since 6.0 with no replacement. Scheduled for removal in 7.0.
 */
@Deprecated(since = "6.0", forRemoval = true)
abstract class BatchListenerFactoryHelper {

	public static <T> List<T> getListeners(StepListener[] listeners, Class<? super T> cls) {
		List<T> list = new ArrayList<>();
		for (StepListener stepListener : listeners) {
			if (cls.isAssignableFrom(stepListener.getClass())) {
				@SuppressWarnings("unchecked")
				T listener = (T) stepListener;
				list.add(listener);
			}
		}
		return list;
	}

}
