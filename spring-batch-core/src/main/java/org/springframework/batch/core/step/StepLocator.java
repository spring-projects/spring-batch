/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import org.jspecify.annotations.Nullable;

/**
 * Interface for locating a {@link Step} instance by name.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public interface StepLocator {

	@Nullable Step getStep(String stepName);

}
