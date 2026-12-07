/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.ldif.support;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ldif.MappingLdifReader;
import org.springframework.ldap.core.LdapAttributes;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Banseok Kim
 */
public abstract class MappingLdifReaderTestSupport extends LdifTestFixtures {

	protected void verify(MappingLdifReader<String> reader, List<String> expectedDns) throws Exception {
		reader.open(new ExecutionContext());
		try {
			List<String> actual = new ArrayList<>();
			String item;
			while ((item = reader.read()) != null) {
				actual.add(item);
			}
			assertThat(actual).containsExactlyElementsOf(expectedDns);
		}
		finally {
			reader.close();
		}
	}

}
