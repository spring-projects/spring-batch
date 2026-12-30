/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.retry;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.retry.interceptor.MethodInvocationRecoverer;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public final class SimpleRecoverer implements MethodInvocationRecoverer<String> {

	private final Log logger = LogFactory.getLog(getClass());

	private final List<String> recovered = new ArrayList<>();

	/**
	 * Public getter for the recovered.
	 * @return the recovered
	 */
	public List<String> getRecovered() {
		return recovered;
	}

	@Override
	public @Nullable String recover(Object[] data, Throwable cause) {
		if (data == null) {
			return null;
		}
		String payload = (String) data[0];
		logger.debug("Recovering: " + payload);
		recovered.add(payload);
		return null;
	}

}