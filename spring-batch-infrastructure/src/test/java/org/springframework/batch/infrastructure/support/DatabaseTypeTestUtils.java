/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;

import org.springframework.batch.infrastructure.support.DatabaseType;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Dave Syer
 * @author Will Schipp
 *
 */
public class DatabaseTypeTestUtils {

	public static DataSource getDataSource(Class<?> driver, String url, String username, String password)
			throws Exception {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName(driver.getName());
		dataSource.setUrl(url);
		dataSource.setUsername(username);
		dataSource.setPassword(password);
		return dataSource;
	}

	public static DataSource getDataSource(Class<?> driver, String url) throws Exception {
		return getDataSource(driver, url, null, null);
	}

	public static DataSource getMockDataSource() throws Exception {
		return getMockDataSource(DatabaseType.HSQL.getProductName());
	}

	public static DataSource getMockDataSource(String databaseProductName) throws Exception {
		return getMockDataSource(databaseProductName, null);
	}

	public static DataSource getMockDataSource(String databaseProductName, String databaseVersion) throws Exception {
		DatabaseMetaData dmd = mock();
		DataSource ds = mock();
		Connection con = mock();
		when(ds.getConnection()).thenReturn(con);
		when(con.getMetaData()).thenReturn(dmd);
		when(dmd.getDatabaseProductName()).thenReturn(databaseProductName);
		if (databaseVersion != null) {
			when(dmd.getDatabaseProductVersion()).thenReturn(databaseVersion);
		}
		return ds;
	}

	public static DataSource getMockDataSource(Exception e) throws Exception {
		DataSource ds = mock();
		when(ds.getConnection()).thenReturn(null);
		return ds;
	}

}
