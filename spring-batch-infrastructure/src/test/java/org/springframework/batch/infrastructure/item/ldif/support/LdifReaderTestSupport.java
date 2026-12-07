/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.ldif.support;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ldif.LdifReader;
import org.springframework.ldap.core.LdapAttributes;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Banseok Kim
 */
public abstract class LdifReaderTestSupport extends LdifTestFixtures {

	protected void verify(LdifReader reader, List<String> expectedDns) throws Exception {
		reader.open(new ExecutionContext());

		List<String> actualDns = new ArrayList<>();
		LdapAttributes item;
		while ((item = reader.read()) != null) {
			actualDns.add(item.getName().toString());
		}

		assertThat(actualDns).containsExactlyElementsOf(expectedDns);

		reader.close();
	}

}
