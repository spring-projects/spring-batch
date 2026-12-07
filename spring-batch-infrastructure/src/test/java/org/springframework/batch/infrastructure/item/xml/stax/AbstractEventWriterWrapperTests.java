/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml.stax;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.xml.namespace.NamespaceContext;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.xml.stax.AbstractEventWriterWrapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Lucas Ward
 * @author Will Schipp
 *
 */
class AbstractEventWriterWrapperTests {

	private final XMLEventWriter xmlEventWriter = mock();

	private final AbstractEventWriterWrapper eventWriterWrapper = new StubEventWriter(xmlEventWriter);

	@Test
	void testAdd() throws XMLStreamException {

		XMLEvent event = mock();
		xmlEventWriter.add(event);
		eventWriterWrapper.add(event);

	}

	@Test
	void testAddReader() throws XMLStreamException {

		XMLEventReader reader = mock();
		xmlEventWriter.add(reader);
		eventWriterWrapper.add(reader);
	}

	@Test
	void testClose() throws XMLStreamException {
		xmlEventWriter.close();
		eventWriterWrapper.close();
	}

	@Test
	void testFlush() throws XMLStreamException {
		xmlEventWriter.flush();
		eventWriterWrapper.flush();
	}

	@Test
	void testGetNamespaceContext() {
		NamespaceContext context = mock();
		when(xmlEventWriter.getNamespaceContext()).thenReturn(context);
		assertEquals(eventWriterWrapper.getNamespaceContext(), context);
	}

	@Test
	void testGetPrefix() throws XMLStreamException {
		String uri = "uri";
		when(xmlEventWriter.getPrefix(uri)).thenReturn(uri);
		assertEquals(eventWriterWrapper.getPrefix(uri), uri);
	}

	@Test
	void testSetDefaultNamespace() throws XMLStreamException {
		String uri = "uri";
		xmlEventWriter.setDefaultNamespace(uri);
		eventWriterWrapper.setDefaultNamespace(uri);
	}

	@Test
	void testSetNamespaceContext() throws XMLStreamException {

		NamespaceContext context = mock();
		xmlEventWriter.setNamespaceContext(context);
		eventWriterWrapper.setNamespaceContext(context);
	}

	@Test
	void testSetPrefix() throws XMLStreamException {

		String uri = "uri";
		String prefix = "prefix";
		xmlEventWriter.setPrefix(prefix, uri);
		eventWriterWrapper.setPrefix(prefix, uri);
	}

	private static class StubEventWriter extends AbstractEventWriterWrapper {

		public StubEventWriter(XMLEventWriter wrappedEventWriter) {
			super(wrappedEventWriter);
		}

	}

}
