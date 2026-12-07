/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.misc.jmx;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Simple module implementation that will always return true to indicate that processing
 * should continue. This is useful for testing graceful shutdown of jobs.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public class InfiniteLoopWriter implements StepExecutionListener, ItemWriter<Object> {

	private static final Log LOG = LogFactory.getLog(InfiniteLoopWriter.class);

	private StepExecution stepExecution;

	private int count = 0;

	/**
	 * @see StepExecutionListener#beforeStep(StepExecution)
	 */
	@Override
	public void beforeStep(StepExecution stepExecution) {
		this.stepExecution = stepExecution;
	}

	public InfiniteLoopWriter() {
		super();
	}

	@Override
	public void write(Chunk<?> items) throws Exception {
		try {
			Thread.sleep(500);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Job interrupted.", e);
		}

		stepExecution.setWriteCount(++count);
		if (LOG.isInfoEnabled()) {
			LOG.info("Executing infinite loop, at count=" + count);
		}
	}

}
