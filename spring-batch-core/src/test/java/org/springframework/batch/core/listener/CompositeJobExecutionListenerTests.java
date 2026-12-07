/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class CompositeJobExecutionListenerTests {

	private final CompositeJobExecutionListener listener = new CompositeJobExecutionListener();

	private final List<String> list = new ArrayList<>();

	@Test
	void testSetListeners() {
		listener.setListeners(Arrays.asList(new JobExecutionListener() {
			@Override
			public void afterJob(JobExecution jobExecution) {
				list.add("fail");
			}
		}, new JobExecutionListener() {
			@Override
			public void afterJob(JobExecution jobExecution) {
				list.add("continue");
			}
		}));
		listener.afterJob(null);
		assertEquals(2, list.size());
	}

	@Test
	void testSetListener() {
		listener.register(new JobExecutionListener() {
			@Override
			public void afterJob(JobExecution jobExecution) {
				list.add("fail");
			}
		});
		listener.afterJob(null);
		assertEquals(1, list.size());
	}

	@Test
	void testOpen() {
		listener.register(new JobExecutionListener() {
			@Override
			public void beforeJob(JobExecution stepExecution) {
				list.add("foo");
			}
		});
		listener.beforeJob(new JobExecution(1L, new JobInstance(11L, "testOpenJob"), new JobParameters()));
		assertEquals(1, list.size());
	}

}
