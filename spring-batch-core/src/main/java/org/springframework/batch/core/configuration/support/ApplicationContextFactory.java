/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.configuration.support;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.job.Job;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Factory for the creation of {@link ApplicationContext} instances. This interface is
 * primarily useful when creating a new {@link ApplicationContext} for a {@link Job}.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 6.2 or later.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface ApplicationContextFactory {

	ConfigurableApplicationContext createApplicationContext();

}
