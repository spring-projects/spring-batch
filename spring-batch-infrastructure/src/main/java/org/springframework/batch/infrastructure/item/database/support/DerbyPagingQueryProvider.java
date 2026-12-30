/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database.support;

import org.springframework.batch.infrastructure.item.database.PagingQueryProvider;
import org.springframework.util.StringUtils;

/**
 * Derby implementation of a {@link PagingQueryProvider} using database specific features.
 *
 * @author Thomas Risberg
 * @author David Thexton
 * @author Michael Minella
 * @author Henning Pöttker
 * @since 2.0
 * @deprecated since 6.1.0 with no replacement. Scheduled for removal in 7.0.0.
 */
@Deprecated(since = "6.1.0", forRemoval = true)
public class DerbyPagingQueryProvider extends AbstractSqlPagingQueryProvider {

	@Override
	public String generateFirstPageQuery(int pageSize) {
		return SqlPagingQueryUtils.generateLimitSqlQuery(this, false, buildLimitClause(pageSize));
	}

	@Override
	public String generateRemainingPagesQuery(int pageSize) {
		if (StringUtils.hasText(getGroupClause())) {
			return SqlPagingQueryUtils.generateLimitGroupedSqlQuery(this, buildLimitClause(pageSize));
		}
		else {
			return SqlPagingQueryUtils.generateLimitSqlQuery(this, true, buildLimitClause(pageSize));
		}
	}

	private String buildLimitClause(int pageSize) {
		return "FETCH FIRST " + pageSize + " ROWS ONLY";
	}

}
