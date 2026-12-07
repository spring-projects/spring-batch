/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author Thomas Risberg
 * @author Dave Syer
 */
abstract class AbstractPagingItemReaderParameterTests {

	protected AbstractPagingItemReader<Foo> tested;

	protected ExecutionContext executionContext = new ExecutionContext();

	@Autowired
	protected DataSource dataSource;

	@BeforeEach
	void setUp() throws Exception {
		tested = getItemReader();
	}

	@AfterEach
	void tearDown() {
		tested.close();
	}

	@Test
	void testRead() throws Exception {

		tested.open(executionContext);

		Foo foo2 = tested.read();
		assertEquals(2, foo2.getValue());

		Foo foo3 = tested.read();
		assertEquals(3, foo3.getValue());

		Foo foo4 = tested.read();
		assertEquals(4, foo4.getValue());

		Foo foo5 = tested.read();
		assertEquals(5, foo5.getValue());

		Object o = tested.read();
		assertNull(o);
	}

	@Test
	void testReadAfterJumpFirstPage() throws Exception {

		executionContext.putInt(getName() + ".read.count", 2);
		tested.open(executionContext);

		Foo foo4 = tested.read();
		assertEquals(4, foo4.getValue());

		Foo foo5 = tested.read();
		assertEquals(5, foo5.getValue());

		Object o = tested.read();
		assertNull(o);
	}

	@Test
	void testReadAfterJumpSecondPage() throws Exception {

		executionContext.putInt(getName() + ".read.count", 3);
		tested.open(executionContext);

		Foo foo5 = tested.read();
		assertEquals(5, foo5.getValue());

		Object o = tested.read();
		assertNull(o);
	}

	protected String getName() {
		return tested.getClass().getSimpleName();
	}

	protected abstract AbstractPagingItemReader<Foo> getItemReader() throws Exception;

}
