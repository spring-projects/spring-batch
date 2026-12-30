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

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.batch.infrastructure.item.support.builder.SynchronizedItemStreamReaderBuilderTests;

import static org.mockito.Mockito.verify;

/**
 * Common parent class for {@link SynchronizedItemStreamReaderTests} and
 * {@link SynchronizedItemStreamReaderBuilderTests}
 *
 * @author Dimitrios Liapis
 * @author Mahmoud Ben Hassine
 *
 */
@ExtendWith(MockitoExtension.class)
public abstract class AbstractSynchronizedItemStreamReaderTests {

	@Mock
	protected ItemStreamReader<Object> delegate;

	private SynchronizedItemStreamReader<Object> synchronizedItemStreamReader;

	private final ExecutionContext testExecutionContext = new ExecutionContext();

	abstract protected SynchronizedItemStreamReader<Object> createNewSynchronizedItemStreamReader();

	@BeforeEach
	void init() {
		this.synchronizedItemStreamReader = createNewSynchronizedItemStreamReader();
	}

	@Test
	void testDelegateReadIsCalled() throws Exception {
		this.synchronizedItemStreamReader.read();
		verify(this.delegate).read();
	}

	@Test
	void testDelegateOpenIsCalled() {
		this.synchronizedItemStreamReader.open(this.testExecutionContext);
		verify(this.delegate).open(this.testExecutionContext);
	}

	@Test
	void testDelegateUpdateIsCalled() {
		this.synchronizedItemStreamReader.update(this.testExecutionContext);
		verify(this.delegate).update(this.testExecutionContext);
	}

	@Test
	void testDelegateCloseIsClosed() {
		this.synchronizedItemStreamReader.close();
		verify(this.delegate).close();
	}

}
