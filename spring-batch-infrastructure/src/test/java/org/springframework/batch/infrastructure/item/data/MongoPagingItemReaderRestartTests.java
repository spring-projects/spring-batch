/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data;

import org.springframework.batch.infrastructure.item.support.AbstractItemCountingItemStreamItemReader;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Mahmoud Ben Hassine
 */
class MongoPagingItemReaderRestartTests extends AbstractPaginatedItemReaderRestartTests {

	@Override
	protected AbstractItemCountingItemStreamItemReader<Integer> createReader(PageSource source, int pageSize) {
		MongoOperations template = mock();
		when(template.find(any(Query.class), eq(Integer.class))).thenAnswer(invocation -> {
			Query query = invocation.getArgument(0);
			return source.page((int) (query.getSkip() / query.getLimit()), query.getLimit());
		});
		MongoPagingItemReader<Integer> reader = new MongoPagingItemReader<>(template, Integer.class);
		reader.setQuery(new Query());
		reader.setPageSize(pageSize);
		return reader;
	}

}
