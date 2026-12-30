/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.support;

import java.io.IOException;
import java.io.Writer;

import org.springframework.batch.infrastructure.item.file.FlatFileHeaderCallback;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.LineCallbackHandler;
import org.springframework.util.Assert;

/**
 * Designed to be registered with both {@link FlatFileItemReader} and
 * {@link FlatFileItemWriter} and copy header line from input file to output file.
 */
public class HeaderCopyCallback implements LineCallbackHandler, FlatFileHeaderCallback {

	private String header = "";

	@Override
	public void handleLine(String line) {
		Assert.notNull(line, "line must not be null");
		this.header = line;
	}

	@Override
	public void writeHeader(Writer writer) throws IOException {
		writer.write("header from input: " + header);
	}

}
