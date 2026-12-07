/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.support;

import java.io.IOException;
import java.io.Writer;

import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.infrastructure.item.file.FlatFileFooterCallback;

/**
 * Writes summary info in the footer of a file.
 */
public class SummaryFooterCallback implements StepExecutionListener, FlatFileFooterCallback {

	private StepExecution stepExecution;

	@Override
	public void writeFooter(Writer writer) throws IOException {
		writer.write("footer - number of items written: " + stepExecution.getWriteCount());
	}

	@Override
	public void beforeStep(StepExecution stepExecution) {
		this.stepExecution = stepExecution;
	}

}
