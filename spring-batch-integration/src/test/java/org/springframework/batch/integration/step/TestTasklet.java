/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.step;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * @author Dave Syer
 *
 */
public class TestTasklet implements Tasklet {

	private boolean fail = false;

	public void setFail(boolean fail) {
		this.fail = fail;
	}

	@Override
	public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		if (fail) {
			throw new IllegalStateException("Planned Tasklet failure");
		}
		return RepeatStatus.FINISHED;
	}

}
