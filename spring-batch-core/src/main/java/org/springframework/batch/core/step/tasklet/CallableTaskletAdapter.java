/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import java.util.concurrent.Callable;

import org.springframework.batch.core.step.StepContribution;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * Adapts a {@link Callable}&lt;{@link RepeatStatus}&gt; to the {@link Tasklet} interface.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CallableTaskletAdapter implements Tasklet {

	private Callable<RepeatStatus> callable;

	/**
	 * Create a new {@link CallableTaskletAdapter} instance.
	 * @param callable the {@link Callable} to use
	 * @since 5.1
	 */
	public CallableTaskletAdapter(Callable<RepeatStatus> callable) {
		this.callable = callable;
	}

	/**
	 * Public setter for the {@link Callable}.
	 * @param callable the {@link Callable} to set
	 */
	public void setCallable(Callable<RepeatStatus> callable) {
		this.callable = callable;
	}

	/**
	 * Execute the provided Callable and return its {@link RepeatStatus}. Ignores the
	 * {@link StepContribution} and the attributes.
	 * @see Tasklet#execute(StepContribution, ChunkContext)
	 */
	@Override
	public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		return callable.call();
	}

}
