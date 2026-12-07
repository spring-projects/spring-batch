/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import org.springframework.batch.infrastructure.item.database.JdbcParameterUtils;

/**
 * @author Thomas Risberg
 */
class JdbcParameterUtilsTests {

	@Test
	void testCountParameterPlaceholders() {
		assertEquals(0, JdbcParameterUtils.countParameterPlaceholders(null, null));
		assertEquals(0, JdbcParameterUtils.countParameterPlaceholders("", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("?", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The \"big\" ? 'bad wolf'", null));
		assertEquals(2, JdbcParameterUtils.countParameterPlaceholders("The big ?? bad wolf", null));
		assertEquals(3, JdbcParameterUtils.countParameterPlaceholders("The big ? ? bad ? wolf", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The \"big?\" 'ba''ad?' ? wolf", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders(":parameter", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The \"big\" :parameter 'bad wolf'", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The big :parameter :parameter bad wolf", null));
		assertEquals(2,
				JdbcParameterUtils.countParameterPlaceholders("The big :parameter :newpar :parameter bad wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big :parameter, :newpar, :parameter bad wolf", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The \"big:\" 'ba''ad:p' :parameter wolf", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("&parameter", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The \"big\" &parameter 'bad wolf'", null));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("The big &parameter &parameter bad wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big &parameter &newparameter &parameter bad wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big &parameter, &newparameter, &parameter bad wolf", null));
		assertEquals(1,
				JdbcParameterUtils.countParameterPlaceholders("The \"big &x  \" 'ba''ad&p' &parameter wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big :parameter, &newparameter, &parameter bad wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big :parameter, &sameparameter, &sameparameter bad wolf", null));
		assertEquals(2, JdbcParameterUtils
			.countParameterPlaceholders("The big :parameter, :sameparameter, :sameparameter bad wolf", null));
		assertEquals(0, JdbcParameterUtils.countParameterPlaceholders("xxx & yyy", null));
		List<String> l = new ArrayList<>();
		assertEquals(3, JdbcParameterUtils.countParameterPlaceholders("select :par1, :par2 :par3", l));
		assertEquals(3, l.size());
	}

	@Test
	void testCountParameterPlaceholdersWithTypeCast() {
		List<String> l = new ArrayList<>();
		assertEquals(2, JdbcParameterUtils.countParameterPlaceholders("INSERT INTO t VALUES (?, ?::jsonb)", l));
		assertEquals(1, JdbcParameterUtils.countParameterPlaceholders("SELECT * FROM t WHERE created::date = ?", l));
		assertTrue(l.isEmpty());
	}

}
