/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.item;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.item.Chunk;

/**
 * Interface for providing {@link Chunk}s to be processed, used by the
 * {@link ChunkOrientedTasklet}
 *
 * @since 2.0
 * @see ChunkOrientedTasklet
 * @deprecated Since 6.0 with no replacement. Scheduled for removal in 7.0.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface ChunkProvider<T> {

	Chunk<T> provide(StepContribution contribution) throws Exception;

	void postProcess(StepContribution contribution, Chunk<T> chunk);

}
