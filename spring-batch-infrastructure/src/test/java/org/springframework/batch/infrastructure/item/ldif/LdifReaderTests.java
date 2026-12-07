/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.ldif;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ldif.support.LdifReaderTestSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Banseok Kim
 */
class LdifReaderTests extends LdifReaderTestSupport {

	@Test
	void readRecordsUsingSetters() throws Exception {
		LdifReader reader = new LdifReader(ldifResource);
		reader.setName("ldif");
		reader.setStrict(true);
		reader.afterPropertiesSet();

		verify(reader, expectedDns());
	}

	@Test
	void missingResourceInStrictModeShouldFailOnOpen() throws Exception {
		LdifReader reader = new LdifReader(missingResource());
		reader.setName("ldif");
		reader.setStrict(true);
		reader.afterPropertiesSet();

		assertThrows(Exception.class, () -> reader.open(new ExecutionContext()));
	}

	@Test
	void skippedRecordsCallbackIsInvoked() throws Exception {
		StringBuilder callback = new StringBuilder();

		LdifReader reader = new LdifReader(ldifResource);
		reader.setName("ldif");
		reader.setRecordsToSkip(1);
		reader.setSkippedRecordsCallback(attributes -> callback.append(attributes.getName().toString()));
		reader.afterPropertiesSet();

		reader.open(new ExecutionContext());
		reader.read();
		reader.close();

		assertEquals("cn=Barbara Jensen,ou=Product Development,dc=airius,dc=com", callback.toString());
	}

}
