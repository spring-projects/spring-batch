/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.support;

import java.util.Collection;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.configuration.DuplicateJobException;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 6.2 or later.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface JobLoader {

	/**
	 * Load an application context and register all the jobs.
	 * @param factory a factory for an application context (containing jobs)
	 * @return a collection of the jobs created
	 * @throws DuplicateJobException if a job with the same name was already registered
	 */
	Collection<Job> load(ApplicationContextFactory factory) throws DuplicateJobException;

	/**
	 * Load an application context and register all the jobs, having first unregistered
	 * them if already registered. Implementations should also close and clean up the
	 * application context previously created (either from this factory or from one with
	 * the same jobs), if possible.
	 * @param factory a factory for an application context (containing jobs)
	 * @return a collection of the jobs created
	 */
	Collection<Job> reload(ApplicationContextFactory factory);

	/**
	 * Unregister all the jobs and close all the contexts created by this loader.
	 */
	void clear();

}
