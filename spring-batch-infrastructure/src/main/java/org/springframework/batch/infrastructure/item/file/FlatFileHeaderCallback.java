/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import java.io.Writer;
import java.io.IOException;

/**
 * Callback interface for writing a header to a file.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public interface FlatFileHeaderCallback {

	/**
	 * Write contents to a file using the supplied {@link Writer}. It is not required to
	 * flush the writer inside this method.
	 * @param writer the {@link Writer} to be used to write the header.
	 * @throws IOException if error occurs during writing.
	 */
	void writeHeader(Writer writer) throws IOException;

}
