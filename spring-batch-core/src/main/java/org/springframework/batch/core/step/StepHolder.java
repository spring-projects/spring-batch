/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

/**
 * Interface for holders of a {@link Step} as a convenience for callers who need access to
 * the underlying instance.
 *
 * @author Dave Syer
 * @since 2.0
 */
public interface StepHolder {

	Step getStep();

}
