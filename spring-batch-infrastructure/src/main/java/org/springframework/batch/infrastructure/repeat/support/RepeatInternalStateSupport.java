/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.support;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class RepeatInternalStateSupport implements RepeatInternalState {

	// Accumulation of failed results.
	private final Set<Throwable> throwables = new HashSet<>();

	@Override
	public Collection<Throwable> getThrowables() {
		return throwables;
	}

}
