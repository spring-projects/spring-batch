/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.mapper;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.file.patternmatching.Address;

public class AddressFieldSetMapper implements FieldSetMapper<Address> {

	public static final String ADDRESSEE_COLUMN = "ADDRESSEE";

	public static final String ADDRESS_LINE1_COLUMN = "ADDR_LINE1";

	public static final String ADDRESS_LINE2_COLUMN = "ADDR_LINE2";

	public static final String CITY_COLUMN = "CITY";

	public static final String ZIP_CODE_COLUMN = "ZIP_CODE";

	public static final String STATE_COLUMN = "STATE";

	public static final String COUNTRY_COLUMN = "COUNTRY";

	@Override
	public Address mapFieldSet(FieldSet fieldSet) {
		Address address = new Address();

		address.setAddressee(fieldSet.readString(ADDRESSEE_COLUMN));
		address.setAddrLine1(fieldSet.readString(ADDRESS_LINE1_COLUMN));
		address.setAddrLine2(fieldSet.readString(ADDRESS_LINE2_COLUMN));
		address.setCity(fieldSet.readString(CITY_COLUMN));
		address.setZipCode(fieldSet.readString(ZIP_CODE_COLUMN));
		address.setState(fieldSet.readString(STATE_COLUMN));
		address.setCountry(fieldSet.readString(COUNTRY_COLUMN));

		return address;
	}

}
