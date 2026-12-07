/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml;

import java.lang.reflect.Method;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLEventWriter;
import javax.xml.transform.Result;
import javax.xml.transform.Source;

/**
 * Utility methods for StAX related tests.
 */
public final class StaxTestUtils {

	public static XMLEventWriter getXmlEventWriter(Result r) throws Exception {
		Method m = r.getClass().getDeclaredMethod("getXMLEventWriter");
		m.setAccessible(true);
		Object result = m.invoke(r);
		return (XMLEventWriter) result;
	}

	public static XMLEventReader getXmlEventReader(Source s) throws Exception {
		Method m = s.getClass().getDeclaredMethod("getXMLEventReader");
		m.setAccessible(true);
		Object result = m.invoke(s);
		return (XMLEventReader) result;
	}

}
