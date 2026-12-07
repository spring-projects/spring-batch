/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml.stax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.io.Writer;
import java.util.LinkedList;
import java.util.List;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventFactory;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.infrastructure.item.xml.stax.UnopenedElementClosingEventWriter;

/**
 * Tests for {@link UnopenedElementClosingEventWriter}
 *
 * @author Jimmy Praet
 */
class UnopenedElementClosingEventWriterTests {

	private UnopenedElementClosingEventWriter writer;

	private XMLEventWriter wrappedWriter;

	private Writer ioWriter;

	private final XMLEventFactory eventFactory = XMLEventFactory.newInstance();

	private final List<QName> unopenedElements = new LinkedList<>();

	private final QName unopenedA = new QName("http://test", "unopened-a", "t");

	private final QName unopenedB = new QName("", "unopened-b", "");

	private final QName other = new QName("http://test", "other", "t");

	@BeforeEach
	void setUp() {
		wrappedWriter = mock();
		ioWriter = mock();
		unopenedElements.add(unopenedA);
		unopenedElements.add(unopenedB);
		writer = new UnopenedElementClosingEventWriter(wrappedWriter, ioWriter, unopenedElements);
	}

	@Test
	void testEndUnopenedElements() throws Exception {
		EndElement endElementB = eventFactory.createEndElement(unopenedB, null);
		writer.add(endElementB);

		EndElement endElementA = eventFactory.createEndElement(unopenedA, null);
		writer.add(endElementA);

		verify(wrappedWriter, Mockito.never()).add(endElementB);
		verify(wrappedWriter, Mockito.never()).add(endElementA);
		verify(wrappedWriter, Mockito.times(2)).flush();
		verify(ioWriter).write("</unopened-b>");
		verify(ioWriter).write("</t:unopened-a>");
		verify(ioWriter, Mockito.times(2)).flush();
	}

	@Test
	void testEndUnopenedElementRemovesFromList() throws Exception {
		EndElement endElement = eventFactory.createEndElement(unopenedB, null);
		writer.add(endElement);

		verify(wrappedWriter, Mockito.never()).add(endElement);
		verify(wrappedWriter).flush();
		verify(ioWriter).write("</unopened-b>");
		verify(ioWriter).flush();

		StartElement startElement = eventFactory.createStartElement(unopenedB, null, null);
		writer.add(startElement);
		endElement = eventFactory.createEndElement(unopenedB, null);
		writer.add(endElement);

		verify(wrappedWriter).add(startElement);
		verify(wrappedWriter).add(endElement);

		// only internal list should be modified
		assertEquals(2, unopenedElements.size());
	}

	@Test
	void testOtherEndElement() throws Exception {
		EndElement endElement = eventFactory.createEndElement(other, null);
		writer.add(endElement);

		verify(wrappedWriter).add(endElement);
	}

	@Test
	void testOtherEvent() throws Exception {
		XMLEvent event = eventFactory.createCharacters("foo");
		writer.add(event);

		verify(wrappedWriter).add(event);
	}

	@Test
	void testIOException() throws Exception {
		EndElement endElementB = eventFactory.createEndElement(unopenedB, null);
		Mockito.doThrow(new IOException("Simulated IOException")).when(ioWriter).write("</unopened-b>");
		assertThrows(XMLStreamException.class, () -> writer.add(endElementB));
	}

}
