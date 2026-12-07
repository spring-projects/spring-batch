/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.batch.infrastructure.item.support.SynchronizedItemStreamWriter;

import static org.mockito.Mockito.verify;

/**
 * Common parent class for {@link SynchronizedItemStreamWriter} related tests.
 *
 * @author Dimitrios Liapis
 * @author Mahmoud Ben Hassine
 *
 */
@ExtendWith(MockitoExtension.class)
public abstract class AbstractSynchronizedItemStreamWriterTests {

	@Mock
	protected ItemStreamWriter<Object> delegate;

	private SynchronizedItemStreamWriter<Object> synchronizedItemStreamWriter;

	private final Chunk<Object> testList = new Chunk<>();

	private final ExecutionContext testExecutionContext = new ExecutionContext();

	abstract protected SynchronizedItemStreamWriter<Object> createNewSynchronizedItemStreamWriter();

	@BeforeEach
	void init() {
		synchronizedItemStreamWriter = createNewSynchronizedItemStreamWriter();
	}

	@Test
	void testDelegateWriteIsCalled() throws Exception {
		synchronizedItemStreamWriter.write(testList);
		verify(delegate).write(testList);
	}

	@Test
	void testDelegateOpenIsCalled() {
		synchronizedItemStreamWriter.open(testExecutionContext);
		verify(delegate).open(testExecutionContext);
	}

	@Test
	void testDelegateUpdateIsCalled() {
		synchronizedItemStreamWriter.update(testExecutionContext);
		verify(delegate).update(testExecutionContext);
	}

	@Test
	void testDelegateCloseIsClosed() {
		synchronizedItemStreamWriter.close();
		verify(delegate).close();
	}

}
