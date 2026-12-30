/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.builder;

import java.util.Iterator;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.job.UnexpectedJobExecutionException;
import org.springframework.batch.core.job.SimpleStepHandler;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.FlowExecution;
import org.springframework.batch.core.job.flow.JobFlowExecutor;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepSupport;
import org.springframework.batch.infrastructure.item.ExecutionContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * @author Dave Syer
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @author Injae Kim
 *
 */
class FlowBuilderTests {

	@Test
	void testNext() throws Exception {
		FlowBuilder<Flow> builder = new FlowBuilder<>("flow");
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("foo", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());

		builder.next(createCompleteStep("stepA"))
			.end()
			.start(new JobFlowExecutor(jobRepository, new SimpleStepHandler(jobRepository), jobExecution));

		Iterator<StepExecution> stepExecutions = jobExecution.getStepExecutions().iterator();
		assertEquals("stepA", stepExecutions.next().getStepName());
		assertFalse(stepExecutions.hasNext());
	}

	@Test
	void testMultipleNext() throws Exception {
		FlowBuilder<Flow> builder = new FlowBuilder<>("flow");
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("foo", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());

		builder.next(createCompleteStep("stepA"))
			.next(createCompleteStep("stepB"))
			.next(createCompleteStep("stepC"))
			.end()
			.start(new JobFlowExecutor(jobRepository, new SimpleStepHandler(jobRepository), jobExecution));

		Iterator<StepExecution> stepExecutions = jobExecution.getStepExecutions().iterator();
		assertEquals("stepA", stepExecutions.next().getStepName());
		assertEquals("stepB", stepExecutions.next().getStepName());
		assertEquals("stepC", stepExecutions.next().getStepName());
		assertFalse(stepExecutions.hasNext());
	}

	@Test
	void testStart() throws Exception {
		FlowBuilder<Flow> builder = new FlowBuilder<>("flow");
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("foo", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());

		builder.start(createCompleteStep("stepA"))
			.end()
			.start(new JobFlowExecutor(jobRepository, new SimpleStepHandler(jobRepository), jobExecution));

		Iterator<StepExecution> stepExecutions = jobExecution.getStepExecutions().iterator();
		assertEquals("stepA", stepExecutions.next().getStepName());
		assertFalse(stepExecutions.hasNext());
	}

	@Test
	void testFrom() throws Exception {
		FlowBuilder<Flow> builder = new FlowBuilder<>("flow");
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("foo", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());

		builder.from(createCompleteStep("stepA"))
			.end()
			.start(new JobFlowExecutor(jobRepository, new SimpleStepHandler(jobRepository), jobExecution));

		Iterator<StepExecution> stepExecutions = jobExecution.getStepExecutions().iterator();
		assertEquals("stepA", stepExecutions.next().getStepName());
		assertFalse(stepExecutions.hasNext());
	}

	@Test
	void testTransitionOrdering() throws Exception {
		FlowBuilder<Flow> builder = new FlowBuilder<>("transitionsFlow");
		JobRepository jobRepository = new ResourcelessJobRepository();
		JobParameters jobParameters = new JobParameters();
		JobInstance jobInstance = jobRepository.createJobInstance("foo", jobParameters);
		JobExecution jobExecution = jobRepository.createJobExecution(jobInstance, jobParameters,
				new ExecutionContext());

		StepSupport stepA = new StepSupport("stepA") {
			@Override
			public void execute(StepExecution stepExecution) throws UnexpectedJobExecutionException {
				stepExecution.setExitStatus(ExitStatus.FAILED);
			}
		};

		StepSupport stepB = new StepSupport("stepB") {
			@Override
			public void execute(StepExecution stepExecution) throws UnexpectedJobExecutionException {
			}
		};

		StepSupport stepC = new StepSupport("stepC") {
			@Override
			public void execute(StepExecution stepExecution) throws UnexpectedJobExecutionException {
			}
		};

		FlowExecution flowExecution = builder.start(stepA)
			.on("*")
			.to(stepB)
			.from(stepA)
			.on("FAILED")
			.to(stepC)
			.end()
			.start(new JobFlowExecutor(jobRepository, new SimpleStepHandler(jobRepository), jobExecution));

		Iterator<StepExecution> stepExecutions = jobExecution.getStepExecutions().iterator();
		assertEquals("stepA", stepExecutions.next().getStepName());
		assertEquals("stepC", stepExecutions.next().getStepName());
		assertFalse(stepExecutions.hasNext());
	}

	private static StepSupport createCompleteStep(String name) {
		return new StepSupport(name) {
			@Override
			public void execute(StepExecution stepExecution) throws UnexpectedJobExecutionException {
				stepExecution.upgradeStatus(BatchStatus.COMPLETED);
				stepExecution.setExitStatus(ExitStatus.COMPLETED);
			}
		};
	}

}
