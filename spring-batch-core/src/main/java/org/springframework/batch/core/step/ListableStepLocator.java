/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import java.util.Collection;

/**
 * Interface for listing {@link Step}s by name.
 *
 * @author Mahmoud Ben Hassine
 * @since 6.0
 * @see org.springframework.batch.core.step.StepLocator
 */
public interface ListableStepLocator extends StepLocator {

	Collection<String> getStepNames();

}
