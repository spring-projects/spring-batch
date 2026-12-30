/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.jspecify.annotations.Nullable;

/**
 * A runtime service locator interface for retrieving job configurations by
 * <code>name</code>.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0 in favor of {@link JobRegistry}. Scheduled for removal in 6.2 or
 * later.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface JobLocator {

	/**
	 * Locates a {@link Job} at runtime.
	 * @param name the name of the {@link Job} which should be unique
	 * @return a {@link Job} identified by the given name
	 * @throws NoSuchJobException if the required configuration can not be found.
	 */
	Job getJob(@Nullable String name) throws NoSuchJobException;

}
