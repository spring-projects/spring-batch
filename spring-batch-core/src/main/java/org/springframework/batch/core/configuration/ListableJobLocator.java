/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration;

import java.util.Collection;

import org.jspecify.annotations.NullUnmarked;

/**
 * A listable extension of {@link JobLocator}.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0, scheduled for removal in 6.2 or later. Use {@link JobRegistry}
 * instead.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface ListableJobLocator extends JobLocator {

	/**
	 * Provides the currently registered job names. The return value is unmodifiable and
	 * disconnected from the underlying registry storage.
	 * @return a collection of String. Empty if none are registered.
	 */
	Collection<String> getJobNames();

}
