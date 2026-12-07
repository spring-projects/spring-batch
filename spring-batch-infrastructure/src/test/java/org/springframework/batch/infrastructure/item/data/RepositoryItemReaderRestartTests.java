/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data;

import org.springframework.batch.infrastructure.item.support.AbstractItemCountingItemStreamItemReader;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.PagingAndSortingRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Mahmoud Ben Hassine
 */
class RepositoryItemReaderRestartTests extends AbstractPaginatedItemReaderRestartTests {

	@Override
	protected AbstractItemCountingItemStreamItemReader<Integer> createReader(PageSource source, int pageSize) {
		PagingAndSortingRepository<Integer, Long> repository = mock();
		when(repository.findAll(any(Pageable.class))).thenAnswer(invocation -> {
			Pageable pageable = invocation.getArgument(0);
			return new PageImpl<>(source.page(pageable.getPageNumber(), pageable.getPageSize()));
		});
		RepositoryItemReader<Integer> reader = new RepositoryItemReader<>(repository);
		reader.setMethodName("findAll");
		reader.setPageSize(pageSize);
		return reader;
	}

}
