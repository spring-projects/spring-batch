/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.mapper;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.file.patternmatching.ShippingInfo;

public class ShippingFieldSetMapper implements FieldSetMapper<ShippingInfo> {

	public static final String ADDITIONAL_SHIPPING_INFO_COLUMN = "ADDITIONAL_SHIPPING_INFO";

	public static final String SHIPPING_TYPE_ID_COLUMN = "SHIPPING_TYPE_ID";

	public static final String SHIPPER_ID_COLUMN = "SHIPPER_ID";

	@Override
	public ShippingInfo mapFieldSet(FieldSet fieldSet) {
		ShippingInfo info = new ShippingInfo();

		info.setShipperId(fieldSet.readString(SHIPPER_ID_COLUMN));
		info.setShippingTypeId(fieldSet.readString(SHIPPING_TYPE_ID_COLUMN));
		info.setShippingInfo(fieldSet.readString(ADDITIONAL_SHIPPING_INFO_COLUMN));

		return info;
	}

}
