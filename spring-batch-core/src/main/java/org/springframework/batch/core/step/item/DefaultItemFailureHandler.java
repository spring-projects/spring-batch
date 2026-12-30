/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.item;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.listener.ItemListenerSupport;
import org.springframework.batch.infrastructure.item.Chunk;

/**
 * Default implementation of the {@link ItemListenerSupport} class that writes all
 * exceptions via commons logging. Since generics can't be used to ensure the list
 * contains exceptions, any non exceptions will be logged out by calling toString on the
 * object.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @deprecated Since 6.0 with no replacement. Scheduled for removal in 7.0.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public class DefaultItemFailureHandler extends ItemListenerSupport<Object, Object> {

	protected static final Log logger = LogFactory.getLog(DefaultItemFailureHandler.class);

	@Override
	public void onReadError(Exception ex) {
		try {
			logger.error("Error encountered while reading", ex);
		}
		catch (Exception exception) {
			logger.error("Invalid type for logging: [" + exception + "]");
		}
	}

	@Override
	public void onWriteError(Exception ex, Chunk<?> item) {
		try {
			logger.error("Error encountered while writing item: [ " + item + "]", ex);
		}
		catch (Exception exception) {
			logger.error("Invalid type for logging: [" + exception + "]");
		}
	}

}
