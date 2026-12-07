/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.xml.stax;

import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

/**
 * Delegating XMLEventWriter, which ignores start and end document events, but passes
 * through everything else.
 *
 * @author peter.zozom
 * @author Robert Kasanicky
 */
public class NoStartEndDocumentStreamWriter extends AbstractEventWriterWrapper {

	public NoStartEndDocumentStreamWriter(XMLEventWriter wrappedEventWriter) {
		super(wrappedEventWriter);
	}

	@Override
	public void add(XMLEvent event) throws XMLStreamException {
		if (!event.isStartDocument() && !event.isEndDocument()) {
			wrappedEventWriter.add(event);
		}
	}

	// prevents OXM Marshallers from closing the XMLEventWriter
	@Override
	public void close() throws XMLStreamException {
		flush();
	}

}
