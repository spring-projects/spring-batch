/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.xml;

import java.io.IOException;

import javax.xml.stream.XMLEventWriter;

/**
 * Callback interface for writing to an XML file - useful e.g. for handling headers and
 * footers.
 *
 * @author Robert Kasanicky
 */
public interface StaxWriterCallback {

	/**
	 * Write contents using the supplied {@link XMLEventWriter}. It is not required to
	 * flush the writer inside this method.
	 * @param writer the {@link XMLEventWriter} to be used to write the contents.
	 * @throws IOException thrown if an error occurs during writing.
	 */
	void write(XMLEventWriter writer) throws IOException;

}
