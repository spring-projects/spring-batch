/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import static org.mockito.Mockito.mock;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.database.support.ColumnMapItemPreparedStatementSetter;

/**
 * @author Lucas Ward
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 */
class ColumnMapExecutionContextRowMapperTests {

	private ColumnMapItemPreparedStatementSetter mapper;

	private Map<String, Object> key;

	private PreparedStatement ps;

	@BeforeEach
	void setUp() {
		ps = mock();
		mapper = new ColumnMapItemPreparedStatementSetter();

		key = new LinkedHashMap<>(2);
		key.put("1", 1);
		key.put("2", 2);
	}

	@Test
	void testCreateExecutionContextFromEmptyKeys() throws Exception {

		mapper.setValues(new HashMap<>(), ps);
	}

	@Test
	void testCreateSetter() throws Exception {

		ps.setObject(1, 1);
		ps.setObject(2, 2);
		mapper.setValues(key, ps);
	}

}
