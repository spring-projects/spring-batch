/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.xml;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.thoughtworks.xstream.security.ExplicitTypePermission;

import org.springframework.batch.infrastructure.item.xml.domain.Trade;
import org.springframework.oxm.Unmarshaller;
import org.springframework.oxm.xstream.XStreamMarshaller;

class XStreamUnmarshallingTests extends AbstractStaxEventReaderItemReaderTests {

	@Override
	protected Unmarshaller getUnmarshaller() {
		XStreamMarshaller unmarshaller = new XStreamMarshaller();
		Map<String, Class<?>> aliasesMap = new HashMap<>();
		aliasesMap.put("trade", Trade.class);
		aliasesMap.put("isin", String.class);
		aliasesMap.put("customer", String.class);
		aliasesMap.put("price", BigDecimal.class);
		unmarshaller.setAliases(aliasesMap);
		ExplicitTypePermission typePermission = new ExplicitTypePermission(new Class[] { Trade.class });
		unmarshaller.setTypePermissions(typePermission);
		return unmarshaller;
	}

}
