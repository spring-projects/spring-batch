/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

/**
 * Basic no-op implementations of all {@link StepListener} interfaces.
 *
 * @author Lucas Ward
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class StepListenerSupport<T, S> extends ItemListenerSupport<T, S>
		implements StepExecutionListener, ChunkListener, SkipListener<T, S> {

}
