/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data;

import org.springframework.batch.infrastructure.item.support.AbstractItemCountingItemStreamItemReader;
import org.springframework.data.domain.SliceImpl;

/**
 * @author Mahmoud Ben Hassine
 */
class PageableItemReaderRestartTests extends AbstractPaginatedItemReaderRestartTests {

	@Override
	protected AbstractItemCountingItemStreamItemReader<Integer> createReader(PageSource source, int pageSize) {
		return new PageableItemReader<>(pageable -> new SliceImpl<>(
				source.page(pageable.getPageNumber(), pageable.getPageSize()), pageable, false), pageSize);
	}

}
