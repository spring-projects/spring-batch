/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.xml.stax;

import java.util.LinkedList;
import java.util.List;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

/**
 * Delegating XMLEventWriter, which collects the QNames of elements that were opened but
 * not closed.
 *
 * @author Jimmy Praet
 * @author Mahmoud Ben Hassine
 * @since 3.0
 */
public class UnclosedElementCollectingEventWriter extends AbstractEventWriterWrapper {

	private final LinkedList<QName> unclosedElements = new LinkedList<>();

	public UnclosedElementCollectingEventWriter(XMLEventWriter wrappedEventWriter) {
		super(wrappedEventWriter);
	}

	@Override
	public void add(XMLEvent event) throws XMLStreamException {
		if (event.isStartElement()) {
			unclosedElements.addLast(event.asStartElement().getName());
		}
		else if (event.isEndElement()) {
			unclosedElements.removeLast();
		}
		super.add(event);
	}

	public List<QName> getUnclosedElements() {
		return unclosedElements;
	}

}
