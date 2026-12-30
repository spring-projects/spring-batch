/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database.support;

import org.springframework.batch.infrastructure.item.database.PagingQueryProvider;

/**
 * Oracle implementation of a {@link PagingQueryProvider} using database specific
 * features.
 *
 * @author Thomas Risberg
 * @author Michael Minella
 * @since 2.0
 */
public class OraclePagingQueryProvider extends AbstractSqlPagingQueryProvider {

	@Override
	public String generateFirstPageQuery(int pageSize) {
		return SqlPagingQueryUtils.generateRowNumSqlQuery(this, false, buildRowNumClause(pageSize));
	}

	@Override
	public String generateRemainingPagesQuery(int pageSize) {
		return SqlPagingQueryUtils.generateRowNumSqlQuery(this, true, buildRowNumClause(pageSize));
	}

	private String buildRowNumClause(int pageSize) {
		return "ROWNUM <= " + pageSize;
	}

}
