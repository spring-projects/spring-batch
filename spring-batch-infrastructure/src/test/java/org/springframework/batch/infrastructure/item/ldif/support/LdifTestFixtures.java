/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.ldif.support;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

/**
 * @author Banseok Kim
 */
public abstract class LdifTestFixtures {

	protected static final String LDIF = """
			dn: cn=Barbara Jensen,ou=Product Development,dc=airius,dc=com
			objectclass: top
			objectclass: person
			objectclass: organizationalPerson
			cn: Barbara Jensen
			sn: Jensen

			dn: cn=Bjorn Jensen,ou=Accounting,dc=airius,dc=com
			objectclass: top
			objectclass: person
			objectclass: organizationalPerson
			cn: Bjorn Jensen
			sn: Jensen

			dn: cn=Gern Jensen,ou=Product Testing,dc=airius,dc=com
			objectclass: top
			objectclass: person
			objectclass: organizationalPerson
			cn: Gern Jensen
			sn: Jensen
			""";

	protected final Resource ldifResource = new ByteArrayResource(LDIF.getBytes(StandardCharsets.UTF_8), "test.ldif");

	protected List<String> expectedDns() {
		return List.of("cn=Barbara Jensen,ou=Product Development,dc=airius,dc=com",
				"cn=Bjorn Jensen,ou=Accounting,dc=airius,dc=com", "cn=Gern Jensen,ou=Product Testing,dc=airius,dc=com");
	}

	protected Resource missingResource() throws IOException {
		Path missing = Files.createTempFile("missing-", ".ldif");
		Files.delete(missing);
		return new FileSystemResource(missing.toFile());
	}

}
