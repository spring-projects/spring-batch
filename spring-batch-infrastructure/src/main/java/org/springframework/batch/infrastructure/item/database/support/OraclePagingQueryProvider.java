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
 * @author Philippe Marschall
 * @since 2.0
 */
public class OraclePagingQueryProvider extends AbstractSqlPagingQueryProvider {

	@Override
	public String generateFirstPageQuery(int pageSize) {
		return SqlPagingQueryUtils.generateLimitSqlQuery(this, false, buildLimitClause(pageSize));
	}

	@Override
	public String generateRemainingPagesQuery(int pageSize) {
		return SqlPagingQueryUtils.generateLimitSqlQuery(this, true, buildLimitClause(pageSize));
	}

	private String buildLimitClause(int pageSize) {
		return "FETCH FIRST " + pageSize + " ROWS ONLY";
	}

}
