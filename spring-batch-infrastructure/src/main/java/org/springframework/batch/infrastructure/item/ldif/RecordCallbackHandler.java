/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.ldif;

import org.springframework.ldap.core.LdapAttributes;

/**
 * This interface can be used to operate on skipped records during open in the
 * {@link LdifReader LdifReader} and the {@link MappingLdifReader MappingLdifReader}.
 *
 * @author Keith Barlow
 *
 */
public interface RecordCallbackHandler {

	/**
	 * Execute operations on the supplied record.
	 * @param attributes represents the record
	 */
	void handleRecord(LdapAttributes attributes);

}