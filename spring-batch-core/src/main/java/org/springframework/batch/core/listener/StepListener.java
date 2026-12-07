/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

/**
 * Marker interface that acts as a parent to all step domain listeners, such as:
 * {@link StepExecutionListener}, {@link ChunkListener}, {@link ItemReadListener}, and
 * {@link ItemWriteListener}
 *
 * @author Lucas Ward
 * @author Dave Syer
 *
 */
public interface StepListener {

}
