/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml.stax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventFactory;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.events.XMLEvent;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.infrastructure.item.xml.stax.UnclosedElementCollectingEventWriter;

/**
 * Tests for {@link UnclosedElementCollectingEventWriter}
 *
 * @author Jimmy Praet
 */
class UnclosedElementCollectingEventWriterTests {

	private final XMLEventWriter wrappedWriter = mock();

	private final UnclosedElementCollectingEventWriter writer = new UnclosedElementCollectingEventWriter(wrappedWriter);

	private final XMLEventFactory eventFactory = XMLEventFactory.newInstance();

	private final QName elementA = new QName("elementA");

	private final QName elementB = new QName("elementB");

	private final QName elementC = new QName("elementC");

	@Test
	void testNoUnclosedElements() throws Exception {
		writer.add(eventFactory.createStartElement(elementA, null, null));
		writer.add(eventFactory.createEndElement(elementA, null));

		assertEquals(0, writer.getUnclosedElements().size());
		verify(wrappedWriter, Mockito.times(2)).add(Mockito.any(XMLEvent.class));
	}

	@Test
	void testSingleUnclosedElement() throws Exception {
		writer.add(eventFactory.createStartElement(elementA, null, null));
		writer.add(eventFactory.createEndElement(elementA, null));
		writer.add(eventFactory.createStartElement(elementB, null, null));

		assertEquals(1, writer.getUnclosedElements().size());
		assertEquals(elementB, writer.getUnclosedElements().get(0));
		verify(wrappedWriter, Mockito.times(3)).add(Mockito.any(XMLEvent.class));
	}

	@Test
	void testMultipleUnclosedElements() throws Exception {
		writer.add(eventFactory.createStartElement(elementA, null, null));
		writer.add(eventFactory.createStartElement(elementB, null, null));
		writer.add(eventFactory.createStartElement(elementC, null, null));
		writer.add(eventFactory.createEndElement(elementC, null));

		assertEquals(2, writer.getUnclosedElements().size());
		assertEquals(elementA, writer.getUnclosedElements().get(0));
		assertEquals(elementB, writer.getUnclosedElements().get(1));
		verify(wrappedWriter, Mockito.times(4)).add(Mockito.any(XMLEvent.class));
	}

	@Test
	void testMultipleIdenticalUnclosedElement() throws Exception {
		writer.add(eventFactory.createStartElement(elementA, null, null));
		writer.add(eventFactory.createStartElement(elementA, null, null));

		assertEquals(2, writer.getUnclosedElements().size());
		assertEquals(elementA, writer.getUnclosedElements().get(0));
		assertEquals(elementA, writer.getUnclosedElements().get(1));
		verify(wrappedWriter, Mockito.times(2)).add(Mockito.any(XMLEvent.class));
	}

}
