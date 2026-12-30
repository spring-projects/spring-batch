/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.infrastructure.item.adapter.AbstractMethodInvokingDelegator;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * A {@link Tasklet} that wraps a method in a POJO. By default the return value is
 * {@link ExitStatus#COMPLETED} unless the delegate POJO itself returns an
 * {@link ExitStatus}. The POJO method is usually going to have no arguments, but a static
 * argument or array of arguments can be used by setting the arguments property.
 *
 * @see AbstractMethodInvokingDelegator
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class MethodInvokingTaskletAdapter extends AbstractMethodInvokingDelegator<Object> implements Tasklet {

	/**
	 * Delegate execution to the target object and translate the return value to an
	 * {@link ExitStatus} by invoking a method in the delegate POJO. Ignores the
	 * {@link StepContribution} and the attributes.
	 *
	 * @see Tasklet#execute(StepContribution, ChunkContext)
	 */
	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		if (getArguments() == null) {
			setArguments(new Object[] { contribution, chunkContext });
		}
		contribution.setExitStatus(mapResult(invokeDelegateMethod()));
		return RepeatStatus.FINISHED;
	}

	/**
	 * If the result is an {@link ExitStatus} already just return that, otherwise return
	 * {@link ExitStatus#COMPLETED}.
	 * @param result the value returned by the delegate method
	 * @return an {@link ExitStatus} consistent with the result
	 */
	protected ExitStatus mapResult(@Nullable Object result) {
		if (result instanceof ExitStatus exitStatus) {
			return exitStatus;
		}
		return ExitStatus.COMPLETED;
	}

}
