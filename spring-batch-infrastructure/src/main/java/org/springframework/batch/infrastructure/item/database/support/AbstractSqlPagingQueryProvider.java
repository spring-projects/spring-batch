/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.batch.infrastructure.item.database.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.database.JdbcParameterUtils;
import org.springframework.batch.infrastructure.item.database.Order;
import org.springframework.batch.infrastructure.item.database.PagingQueryProvider;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Abstract SQL Paging Query Provider to serve as a base class for all provided SQL paging
 * query providers.
 * <p>
 * Any implementation must provide a way to specify the select clause, from clause and
 * optionally a where clause. In addition a way to specify a single column sort key must
 * also be provided. This sort key will be used to provide the paging functionality. It is
 * recommended that there should be an index for the sort key to provide better
 * performance.
 * <p>
 * Provides properties and preparation for the mandatory "selectClause" and "fromClause"
 * as well as for the optional "whereClause". Also provides property for the mandatory
 * "sortKeys". <b>Note:</b> The columns that make up the sort key must be a true key and
 * not just a column to order by. It is important to have a unique key constraint on the
 * sort key to guarantee that no data is lost between executions.
 *
 * @author Thomas Risberg
 * @author Dave Syer
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @author Benjamin Hetz
 * @author Stefano Cordio
 * @author Jinhui Kim
 * @since 2.0
 */
public abstract class AbstractSqlPagingQueryProvider implements PagingQueryProvider {

	private @Nullable String selectClause;

	private @Nullable String fromClause;

	private @Nullable String whereClause;

	private Map<String, Order> sortKeys = new LinkedHashMap<>();

	private @Nullable String groupClause;

	private int parameterCount;

	private boolean usingNamedParameters;

	/**
	 * The setter for the group by clause
	 * @param groupClause SQL GROUP BY clause part of the SQL query string
	 */
	public void setGroupClause(@Nullable String groupClause) {
		this.groupClause = StringUtils.hasText(groupClause) ? removeKeyWord("group by", groupClause) : null;
	}

	/**
	 * The getter for the group by clause
	 * @return SQL GROUP BY clause part of the SQL query string
	 */
	public @Nullable String getGroupClause() {
		return this.groupClause;
	}

	/**
	 * @param selectClause SELECT clause part of SQL query string
	 */
	public void setSelectClause(String selectClause) {
		this.selectClause = removeKeyWord("select", selectClause);
	}

	/**
	 * @return SQL SELECT clause part of SQL query string
	 */
	protected @Nullable String getSelectClause() {
		return selectClause;
	}

	/**
	 * @param fromClause FROM clause part of SQL query string
	 */
	public void setFromClause(String fromClause) {
		this.fromClause = removeKeyWord("from", fromClause);
	}

	/**
	 * @return SQL FROM clause part of SQL query string
	 */
	protected @Nullable String getFromClause() {
		return fromClause;
	}

	/**
	 * @param whereClause WHERE clause part of SQL query string
	 */
	public void setWhereClause(@Nullable String whereClause) {
		if (StringUtils.hasText(whereClause)) {
			this.whereClause = removeKeyWord("where", whereClause);
		}
		else {
			this.whereClause = null;
		}
	}

	/**
	 * @return SQL WHERE clause part of SQL query string
	 */
	protected @Nullable String getWhereClause() {
		return whereClause;
	}

	/**
	 * A Map of sort keys, where each key is a SQL column reference used both to order the
	 * generated query and to read the sort key back for the page that follows. A key may
	 * be a column label ({@code id}), a qualified reference ({@code p.id}), or an ANSI
	 * double-quoted identifier ({@code "A"} or {@code p."A"}): a quoted identifier is
	 * matched against the result set column label as written, since a delimited
	 * identifier is case sensitive, and spaces inside the quotes are kept.
	 * <p>
	 * When the query uses named parameters, a key that contains a character which is not
	 * allowed in an unquoted parameter name (a quote character, for example) is bound
	 * with the {@code :{...}} form. That form cannot carry the characters <code>{</code>,
	 * <code>}</code> or <code>:</code> in the parameter name, so a sort key containing
	 * one of them is supported with positional parameters only.
	 * @param sortKeys key to use to sort and limit page content
	 */
	public void setSortKeys(Map<String, Order> sortKeys) {
		this.sortKeys = sortKeys;
	}

	/**
	 * A Map&lt;String, Boolean&gt; of sort columns as the key and boolean for
	 * ascending/descending (ascending = true).
	 * @return keys to use to sort and limit page content
	 */
	@Override
	public Map<String, Order> getSortKeys() {
		return sortKeys;
	}

	@Override
	public int getParameterCount() {
		return parameterCount;
	}

	@Override
	public boolean isUsingNamedParameters() {
		return usingNamedParameters;
	}

	/**
	 * The sort key placeholder will vary depending on whether named parameters or
	 * traditional placeholders are used in query strings. A sort key can be a quoted or
	 * qualified SQL column reference, such as {@code "A"} or {@code t."A"}. As the quote
	 * characters are not valid in a plain named parameter, such a key is wrapped in the
	 * {@code :{...}} form, in which the braces delimit the parameter name.
	 * @return placeholder for sortKey.
	 */
	@Override
	public String getSortKeyPlaceHolder(String keyName) {
		if (!usingNamedParameters) {
			return "?";
		}
		String parameterName = "_" + keyName;
		// A sort key can be a quoted or qualified column reference (for example "A"
		// or t."A"), which is not a valid unquoted named parameter name
		return isPlainParameterName(parameterName) ? ":" + parameterName : ":{" + parameterName + "}";
	}

	private static boolean isPlainParameterName(String parameterName) {
		for (int i = 0; i < parameterName.length(); i++) {
			char c = parameterName.charAt(i);
			if (!Character.isLetterOrDigit(c) && c != '_' && c != '.') {
				return false;
			}
		}
		return true;
	}

	/**
	 * Check mandatory properties.
	 * @see org.springframework.beans.factory.InitializingBean#afterPropertiesSet()
	 */
	@Override
	public void init(DataSource dataSource) throws Exception {
		Assert.notNull(dataSource, "A DataSource is required");
		Assert.hasLength(selectClause, "selectClause must be specified");
		Assert.hasLength(fromClause, "fromClause must be specified");
		Assert.notEmpty(sortKeys, "sortKey must be specified");
		StringBuilder sql = new StringBuilder(64);
		sql.append("SELECT ").append(selectClause);
		sql.append(" FROM ").append(fromClause);
		if (whereClause != null) {
			sql.append(" WHERE ").append(whereClause);
		}
		if (groupClause != null) {
			sql.append(" GROUP BY ").append(groupClause);
		}
		List<String> namedParameters = new ArrayList<>();
		parameterCount = JdbcParameterUtils.countParameterPlaceholders(sql.toString(), namedParameters);
		if (!namedParameters.isEmpty()) {
			if (parameterCount != namedParameters.size()) {
				throw new InvalidDataAccessApiUsageException(
						"You can't use both named parameters and classic \"?\" placeholders: " + sql);
			}
			usingNamedParameters = true;
		}
	}

	/**
	 * Method generating the query string to be used for retrieving the first page. This
	 * method must be implemented in subclasses.
	 * @param pageSize number of rows to read per page
	 * @return query string
	 */
	@Override
	public abstract String generateFirstPageQuery(int pageSize);

	/**
	 * Method generating the query string to be used for retrieving the pages following
	 * the first page. This method must be implemented in subclasses.
	 * @param pageSize number of rows to read per page
	 * @return query string
	 */
	@Override
	public abstract String generateRemainingPagesQuery(int pageSize);

	private String removeKeyWord(String keyWord, String clause) {
		String temp = clause.trim();
		int length = keyWord.length();
		if (temp.toLowerCase().startsWith(keyWord) && Character.isWhitespace(temp.charAt(length))
				&& temp.length() > length + 1) {
			return temp.substring(length + 1);
		}
		else {
			return temp;
		}
	}

	/**
	 * @return sortKey key to use to sort and limit page content (without alias)
	 */
	@Override
	public Map<String, Order> getSortKeysWithoutAliases() {
		Map<String, Order> sortKeysWithoutAliases = new LinkedHashMap<>();

		for (Map.Entry<String, Order> sortKeyEntry : sortKeys.entrySet()) {
			String key = sortKeyEntry.getKey();
			int separator = key.indexOf('.');
			if (separator > 0) {
				int columnIndex = separator + 1;
				if (columnIndex < key.length()) {
					sortKeysWithoutAliases.put(key.substring(columnIndex), sortKeyEntry.getValue());
				}
			}
			else {
				sortKeysWithoutAliases.put(sortKeyEntry.getKey(), sortKeyEntry.getValue());
			}
		}

		return sortKeysWithoutAliases;
	}

}
