/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.item;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.item.Chunk;

/**
 * Interface defined for processing {@link Chunk}s.
 *
 * @author Mahmoud Ben Hassine
 * @author Kyeonghoon Lee (Add FunctionalInterface annotation)
 * @since 2.0
 */
@FunctionalInterface
public interface ChunkProcessor<I> {

	@Deprecated(since = "6.0", forRemoval = true)
	default void process(StepContribution contribution, Chunk<I> chunk) throws Exception {
		process(chunk, contribution);
	}

	/**
	 * Process the given chunk and update the contribution.
	 * @param chunk the chunk to process
	 * @param contribution the current step contribution
	 * @throws Exception if there is any error during processing
	 * @since 6.0
	 */
	void process(Chunk<I> chunk, StepContribution contribution) throws Exception;

}
