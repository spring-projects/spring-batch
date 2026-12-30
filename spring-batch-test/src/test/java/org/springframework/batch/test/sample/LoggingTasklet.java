/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.sample;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

public class LoggingTasklet implements Tasklet {

	protected static final Log logger = LogFactory.getLog(LoggingTasklet.class);

	private int id = 0;

	public LoggingTasklet(int id) {
		this.id = id;
	}

	@Override
	public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		logger.info("tasklet executing: id=" + id);
		return RepeatStatus.FINISHED;
	}

}
