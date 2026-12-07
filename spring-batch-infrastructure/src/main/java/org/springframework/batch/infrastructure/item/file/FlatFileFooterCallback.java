/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import java.io.Writer;
import java.io.IOException;

/**
 * Callback interface for writing a footer to a file.
 *
 * @author Robert Kasanicky
 */
public interface FlatFileFooterCallback {

	/**
	 * Write contents to a file using the supplied {@link Writer}. It is not required to
	 * flush the writer inside this method.
	 * @param writer the {@link Writer} to be used to write the footer.
	 * @throws IOException if error occurs during writing.
	 */
	void writeFooter(Writer writer) throws IOException;

}
