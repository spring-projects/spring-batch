/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.xml.stax;

import org.jspecify.annotations.Nullable;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

/**
 * Delegates all functionality to the wrapped reader allowing subclasses to override only
 * the methods they want to change.
 *
 * @author Robert Kasanicky
 */
abstract class AbstractEventReaderWrapper implements XMLEventReader {

	protected XMLEventReader wrappedEventReader;

	public AbstractEventReaderWrapper(XMLEventReader wrappedEventReader) {
		this.wrappedEventReader = wrappedEventReader;
	}

	@Override
	public void close() throws XMLStreamException {
		wrappedEventReader.close();

	}

	@Override
	public String getElementText() throws XMLStreamException {
		return wrappedEventReader.getElementText();
	}

	@Override
	public Object getProperty(String name) throws IllegalArgumentException {
		return wrappedEventReader.getProperty(name);
	}

	@Override
	public boolean hasNext() {
		return wrappedEventReader.hasNext();
	}

	@Override
	public XMLEvent nextEvent() throws XMLStreamException {
		return wrappedEventReader.nextEvent();
	}

	@Override
	public XMLEvent nextTag() throws XMLStreamException {
		return wrappedEventReader.nextTag();
	}

	@Override
	public @Nullable XMLEvent peek() throws XMLStreamException {
		return wrappedEventReader.peek();
	}

	@Override
	public Object next() {
		return wrappedEventReader.next();
	}

	@Override
	public void remove() {
		wrappedEventReader.remove();
	}

}
