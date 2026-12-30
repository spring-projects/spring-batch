/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.support;

import java.beans.PropertyEditorSupport;

import org.springframework.util.StringUtils;

public class IntArrayPropertyEditor extends PropertyEditorSupport {

	@Override
	public void setAsText(String text) throws IllegalArgumentException {
		String[] strs = StringUtils.commaDelimitedListToStringArray(text);
		int[] value = new int[strs.length];
		for (int i = 0; i < value.length; i++) {
			value[i] = Integer.parseInt(strs[i].trim());
		}
		setValue(value);
	}

}
