/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.ldif;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ldif.support.MappingLdifReaderTestSupport;
import org.springframework.ldap.core.LdapAttributes;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Banseok Kim
 */
class MappingLdifReaderTests extends MappingLdifReaderTestSupport {

	@Test
	void readRecordsMappingToDnStringUsingSetters() throws Exception {
		MappingLdifReader<String> reader = new MappingLdifReader<>(ldifResource);
		reader.setName("ldif");
		reader.setRecordMapper(new StringMapper());
		reader.setStrict(true);
		reader.afterPropertiesSet();

		verify(reader, expectedDns());
	}

	@Test
	void missingResourceInStrictModeShouldFailOnOpen() throws Exception {
		MappingLdifReader<String> reader = new MappingLdifReader<>(missingResource());
		reader.setName("ldif");
		reader.setRecordMapper(new StringMapper());
		reader.setStrict(true);
		reader.afterPropertiesSet();

		assertThrows(Exception.class, () -> reader.open(new ExecutionContext()));
	}

	private static class StringMapper implements RecordMapper<String> {

		@Override
		public @Nullable String mapRecord(@Nullable LdapAttributes attributes) {
			if (attributes == null) {
				return null;
			}
			return attributes.getName().toString();
		}

	}

}
