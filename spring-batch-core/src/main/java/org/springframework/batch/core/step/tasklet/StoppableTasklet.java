/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.step.StepContribution;

/**
 * An extension to the {@link Tasklet} interface to allow users to add logic for stopping
 * a tasklet. It is up to each implementation as to how the stop will behave. The only
 * guarantee provided by the framework is that a call to {@link JobOperator#stop(long)}
 * will attempt to call the stop method on any currently running StoppableTasklet. The
 * call to {@link StoppableTasklet#stop()} will be from a thread other than the thread
 * executing
 * {@link org.springframework.batch.core.step.tasklet.Tasklet#execute(StepContribution, org.springframework.batch.core.scope.context.ChunkContext)}
 * so the appropriate thread safety and visibility controls should be put in place.
 *
 * @author Will Schipp
 * @author Hyunsang Han
 * @since 3.0
 */
public interface StoppableTasklet extends Tasklet {

	/**
	 * Used to signal that the job this {@link Tasklet} is executing within has been
	 * requested to stop.
	 * @deprecated Since 6.0, use {@link #stop(StepExecution)} instead.
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	void stop();

	/**
	 * Used to signal that the job should stop, providing access to the current
	 * {@link StepExecution} context.
	 * @param stepExecution the current {@link StepExecution} context in which the job is
	 * being executed
	 * @since 6.0
	 */
	default void stop(StepExecution stepExecution) {
		stop();
	}

}
