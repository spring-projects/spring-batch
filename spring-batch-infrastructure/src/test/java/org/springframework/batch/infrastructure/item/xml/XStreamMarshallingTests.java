/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml;

import org.springframework.batch.infrastructure.item.xml.domain.Trade;
import org.springframework.oxm.Marshaller;
import org.springframework.oxm.xstream.XStreamMarshaller;

import java.util.Collections;

class XStreamMarshallingTests extends AbstractStaxEventWriterItemWriterTests {

	@Override
	protected Marshaller getMarshaller() {
		XStreamMarshaller marshaller = new XStreamMarshaller();
		// marshaller.addAlias("trade", Trade.class);
		marshaller.setAliases(Collections.singletonMap("trade", Trade.class));
		// in XStreamMarshaller.marshalSaxHandlers() method is used SaxWriter, which is
		// configured
		// to include enclosing document (SaxWriter.includeEnclosingDocument is always set
		// to TRUE)
		return marshaller;
	}

}
