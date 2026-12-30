/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.job.Job;

/**
 * Strategy for creating a single job.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface JobFactory {

	/**
	 * Create a new instance of {@link Job}.
	 * @return The {@link Job}.
	 */
	Job createJob();

	/**
	 * @return The {@link String} that contains the {@link Job} name.
	 */
	String getJobName();

}
