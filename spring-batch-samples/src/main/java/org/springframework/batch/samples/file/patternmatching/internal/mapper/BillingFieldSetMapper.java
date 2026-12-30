/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.mapper;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.file.patternmatching.BillingInfo;

public class BillingFieldSetMapper implements FieldSetMapper<BillingInfo> {

	public static final String PAYMENT_TYPE_ID_COLUMN = "PAYMENT_TYPE_ID";

	public static final String PAYMENT_DESC_COLUMN = "PAYMENT_DESC";

	@Override
	public BillingInfo mapFieldSet(FieldSet fieldSet) {
		BillingInfo info = new BillingInfo();

		info.setPaymentId(fieldSet.readString(PAYMENT_TYPE_ID_COLUMN));
		info.setPaymentDesc(fieldSet.readString(PAYMENT_DESC_COLUMN));

		return info;
	}

}
