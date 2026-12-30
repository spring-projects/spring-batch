/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.file.patternmatching.internal.extractor;

import org.springframework.batch.infrastructure.item.file.transform.FieldExtractor;
import org.springframework.batch.samples.file.patternmatching.LineItem;

/**
 * @author Dan Garrette
 * @since 2.0.1
 */
public class LineItemFieldExtractor implements FieldExtractor<LineItem> {

	@Override
	public Object[] extract(LineItem item) {
		return new Object[] { "ITEM:", item.getItemId(), item.getPrice() };
	}

}
