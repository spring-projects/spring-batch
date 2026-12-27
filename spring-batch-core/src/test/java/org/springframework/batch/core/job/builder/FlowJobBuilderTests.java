/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.builder;

import org.springframework.batch.infrastructure.support.DatabaseType;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchConstants;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.*;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.FlowStep;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.job.flow.support.StateTransition;
import org.springframework.batch.core.job.flow.support.state.EndState;
import org.springframework.batch.core.job.flow.support.state.StepState;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JdbcJobRepositoryFactoryBean;
import org.springframework.batch.core.step.StepSupport;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.TaskletStep;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class FlowJobBuilderTests {

	private JobRepository jobRepository;

	private JobExecution execution;

	private JobInstance jobInstance;

	private final StepSupport step1 = new StepSupport("step1") {
		@Override
		public void execute(StepExecution stepExecution)
				throws JobInterruptedException, UnexpectedJobExecutionException {
			stepExecution.upgradeStatus(BatchStatus.COMPLETED);
			stepExecution.setExitStatus(ExitStatus.COMPLETED);
			jobRepository.update(stepExecution);
		}
	};

	private final StepSupport fails = new StepSupport("fails") {
		@Override
		public void execute(StepExecution stepExecution)
				throws JobInterruptedException, UnexpectedJobExecutionException {
			stepExecution.upgradeStatus(BatchStatus.FAILED);
			stepExecution.setExitStatus(ExitStatus.FAILED);
			jobRepository.update(stepExecution);
		}
	};

	private final StepSupport step2 = new StepSupport("step2") {
		@Override
		public void execute(StepExecution stepExecution)
				throws JobInterruptedException, UnexpectedJobExecutionException {
			stepExecution.upgradeStatus(BatchStatus.COMPLETED);
			stepExecution.setExitStatus(ExitStatus.COMPLETED);
			jobRepository.update(stepExecution);
		}
	};

	private final StepSupport step3 = new StepSupport("step3") {
		@Override
		public void execute(StepExecution stepExecution)
				throws JobInterruptedException, UnexpectedJobExecutionException {
			stepExecution.upgradeStatus(BatchStatus.COMPLETED);
			stepExecution.setExitStatus(ExitStatus.COMPLETED);
			jobRepository.update(stepExecution);
		}
	};

	@BeforeEach
	void init() throws Exception {
		EmbeddedDatabase embeddedDatabase = new EmbeddedDatabaseBuilder()
			.addScript(DatabaseType.HSQL.getProductSchemaDrop())
			.addScript(DatabaseType.HSQL.getProductSchema())
			.generateUniqueName(true)
			.build();
		JdbcJobRepositoryFactoryBean factory = new JdbcJobRepositoryFactoryBean();
		factory.setDataSource(embeddedDatabase);
		factory.setTransactionManager(new JdbcTransactionManager(embeddedDatabase));
		factory.afterPropertiesSet();
		jobRepository = factory.getObject();
		JobParameters jobParameters = new JobParameters();
		jobInstance = jobRepository.createJobInstance("flow", jobParameters);
		execution = jobRepository.createJobExecution(jobInstance, jobParameters, new ExecutionContext());
	}

	@Test
	void testBuildOnOneLine() throws JobInterruptedException {
		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1)
			.on("COMPLETED")
			.to(step2)
			.end()
			.preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildSingleFlow() throws JobInterruptedException {
		Flow flow = new FlowBuilder<Flow>("subflow").from(step1).next(step2).build();
		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(flow).end().preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildSingleFlowAddingStepsViaNext() throws JobInterruptedException {
		Flow flow = new FlowBuilder<Flow>("subflow").next(step1).next(step2).build();
		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(flow).end().preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildOverTwoLines() throws JobInterruptedException {
		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1).on("COMPLETED").to(step2).end();
		builder.preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildSubflow() throws JobInterruptedException {
		Flow flow = new FlowBuilder<Flow>("subflow").from(step1).end();
		JobFlowBuilder builder = new JobBuilder("flow", jobRepository).start(flow);
		builder.on("COMPLETED").to(step2);
		builder.end().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	// FIXME work in the IDE but not on the command line
	@Disabled
	@Test
	void testBuildSplit() throws JobInterruptedException {
		Flow flow = new FlowBuilder<Flow>("subflow").from(step1).end();
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step2);
		builder.split(new SimpleAsyncTaskExecutor()).add(flow).end();
		builder.preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testNestedSplitsWithSingleThread() throws JobInterruptedException {
		SimpleAsyncTaskExecutor taskExecutor = new SimpleAsyncTaskExecutor();
		taskExecutor.setConcurrencyLimit(1);

		FlowBuilder<SimpleFlow> flowBuilder = new FlowBuilder<>("flow");
		FlowBuilder.SplitBuilder<SimpleFlow> splitBuilder = flowBuilder.split(taskExecutor);
		splitBuilder.add(new FlowBuilder<Flow>("subflow1").from(step1).end());
		splitBuilder.add(new FlowBuilder<Flow>("subflow2").from(step2).end());
		Job job = new JobBuilder("job", jobRepository).start(flowBuilder.build()).end().build();
		job.execute(execution);

		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	// FIXME work in the IDE but not on the command line
	@Disabled
	@Test
	void testBuildSplitUsingStartAndAdd_BATCH_2346() throws JobInterruptedException {
		Flow subflow1 = new FlowBuilder<Flow>("subflow1").from(step2).end();
		Flow subflow2 = new FlowBuilder<Flow>("subflow2").from(step3).end();
		Flow splitflow = new FlowBuilder<Flow>("splitflow").start(subflow1)
			.split(new SimpleAsyncTaskExecutor())
			.add(subflow2)
			.build();

		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(splitflow).end();
		builder.preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	// FIXME work in the IDE but not on the command line
	@Disabled
	@Test
	void testBuildSplit_BATCH_2282() throws JobInterruptedException {
		Flow flow1 = new FlowBuilder<Flow>("subflow1").from(step1).end();
		Flow flow2 = new FlowBuilder<Flow>("subflow2").from(step2).end();
		Flow splitFlow = new FlowBuilder<Flow>("splitflow").split(new SimpleAsyncTaskExecutor())
			.add(flow1, flow2)
			.build();
		FlowJobBuilder builder = new JobBuilder("flow", jobRepository).start(splitFlow).end();
		builder.preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildDecision() throws JobInterruptedException {
		JobExecutionDecider decider = new JobExecutionDecider() {
			private int count = 0;

			@Override
			public FlowExecutionStatus decide(JobExecution jobExecution, @Nullable StepExecution stepExecution) {
				count++;
				return count < 2 ? new FlowExecutionStatus("ONGOING") : FlowExecutionStatus.COMPLETED;
			}
		};
		step1.setAllowStartIfComplete(true);
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1);
		builder.next(decider).on("COMPLETED").end().from(decider).on("*").to(step1).end();
		builder.preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void restartSkipsCompletedStepsOnlyUntilTheFlowLoopsBack() throws Exception {
		JobExecution restart = restart(loopingJob(this.step1, this.step2, failingStep("retry", 1)));

		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("retry", "step1", "step2", "retry", "step3"), stepNames(restart));
	}

	@Test
	void restartRespectsStartLimitWhenTheFlowLoopsBack() throws Exception {
		this.step1.setStartLimit(1);

		JobExecution restart = restart(loopingJob(this.step1, this.step2, failingStep("retry", 1)));

		assertEquals(BatchStatus.FAILED, restart.getStatus());
		assertEquals(List.of("retry"), stepNames(restart));
		Assertions.assertInstanceOf(StartLimitExceededException.class,
				NestedExceptionUtils.getMostSpecificCause(restart.getFailureExceptions().get(0)));
	}

	@Test
	void restartSkipsSharedStepInDistinctFlowsBeforeTheFailure() throws Exception {
		this.step1.setStartLimit(2);
		Flow first = new FlowBuilder<Flow>("first").start(this.step1).build();
		Flow second = new FlowBuilder<Flow>("second").start(this.step1).build();
		Job job = new JobBuilder("flow", this.jobRepository).start(first)
			.next(second)
			.next(failingStep("retry", 1))
			.end()
			.build();

		JobExecution restart = restart(job);

		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("retry"), stepNames(restart));
	}

	@Test
	void restartSkipsTheCompletedBranchWhenASplitReusesTheSameThread() throws Exception {
		Flow interrupted = new FlowBuilder<Flow>("interrupted").start(failingStep("retry", 1)).build();
		Flow completed = new FlowBuilder<Flow>("completed").start(this.step1).build();
		Flow split = new FlowBuilder<Flow>("split").split(new SyncTaskExecutor()).add(interrupted, completed).build();
		Job job = new JobBuilder("flow", this.jobRepository).start(split).end().build();

		JobExecution restart = restart(job);

		assertEquals(List.of("retry", "step1"), stepNames(this.execution));
		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("retry"), stepNames(restart));
	}

	@Test
	void restartKeepsCompletedStepsFromAnEarlierExecutionAfterAnotherFailure() throws Exception {
		TaskletStep first = failingStep("first", 2);
		first.setAllowStartIfComplete(true);
		Job job = new JobBuilder("flow", this.jobRepository).start(first)
			.next(this.step1)
			.next(failingStep("retry", 1))
			.on("COMPLETED")
			.end()
			.end()
			.build();
		JobExecution second = restart(job);
		assertEquals(List.of("first"), stepNames(second));

		JobExecution third = restart(job, second);

		assertEquals(BatchStatus.COMPLETED, third.getStatus());
		assertEquals(List.of("first", "retry"), stepNames(third));
	}

	@Test
	void restartRunsChildrenWhenTheFlowLoopsBackToAFlowStep() throws Exception {
		Flow flow = new FlowBuilder<Flow>("inner").start(this.step1)
			.next(this.step2)
			.next(failingStep("retry", 1))
			.build();
		Step parent = new StepBuilder("parent", this.jobRepository).flow(flow).build();
		JobExecution restart = restart(loopingJob(parent));

		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("parent", "retry", "parent", "step1", "step2", "retry", "step3"), stepNames(restart));
		StepExecution child = restart.getStepExecutions()
			.stream()
			.filter(step -> step.getStepName().equals("step1"))
			.findFirst()
			.orElseThrow();
		assertEquals(FlowStep.class.getName(), child.getExecutionContext().getString(BatchConstants.BATCH_STEP_TYPE));
	}

	@Test
	void restartRunsSkippedStepsAfterLeavingAndReenteringASubflow() throws Exception {
		Flow flow = new FlowBuilder<Flow>("inner").start(this.step1).next(failingStep("retry", 1)).build();
		JobExecutionDecider decider = repeatOnce();
		Job job = new JobBuilder("flow", this.jobRepository).start(flow)
			.next(decider)
			.on("REPEAT")
			.to(flow)
			.from(decider)
			.on("COMPLETED")
			.to(this.step3)
			.end()
			.build();

		JobExecution restart = restart(job);

		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("retry", "step1", "retry", "step3"), stepNames(restart));
	}

	@Test
	void restartRunsRemainingStepsAfterFailureInSecondIteration() throws Exception {
		JobExecution restart = restart(loopingJob(this.step1, failingStep("retry", 2), this.step2));

		assertEquals(BatchStatus.COMPLETED, restart.getStatus());
		assertEquals(List.of("retry", "step2", "step3"), stepNames(restart));
	}

	@Test
	void restartRunsRemainingStepsAfterRepeatedFailureInSecondIteration() throws Exception {
		Job job = loopingJob(this.step1, failingStep("retry", 2, 3), this.step2);
		JobExecution second = restart(job);
		assertEquals(List.of("retry"), stepNames(second));

		JobExecution third = restart(job, second);

		assertEquals(BatchStatus.COMPLETED, third.getStatus());
		assertEquals(List.of("retry", "step2", "step3"), stepNames(third));
	}

	private Job loopingJob(Step first, Step... remaining) {
		FlowBuilder<Flow> builder = new FlowBuilder<Flow>("loop").start(first);
		for (Step step : remaining) {
			builder.next(step);
		}
		JobExecutionDecider decider = repeatOnce();
		Flow flow = builder.next(decider).on("REPEAT").to(first).from(decider).on("COMPLETED").to(this.step3).build();
		return new JobBuilder("flow", this.jobRepository).start(flow).end().build();
	}

	private JobExecutionDecider repeatOnce() {
		AtomicInteger iterations = new AtomicInteger();
		return (jobExecution, stepExecution) -> (iterations.incrementAndGet() == 1 ? new FlowExecutionStatus("REPEAT")
				: FlowExecutionStatus.COMPLETED);
	}

	private TaskletStep failingStep(String name, Integer... failOnAttempts) {
		AtomicInteger attempts = new AtomicInteger();
		List<Integer> failures = List.of(failOnAttempts);
		return new StepBuilder(name, this.jobRepository).tasklet((contribution, chunkContext) -> {
			int attempt = attempts.incrementAndGet();
			if (failures.contains(attempt)) {
				throw new IllegalStateException("Fail on attempt " + attempt);
			}
			return RepeatStatus.FINISHED;
		}).build();
	}

	private JobExecution restart(Job job) throws Exception {
		job.execute(this.execution);
		return restart(job, this.execution);
	}

	private JobExecution restart(Job job, JobExecution previous) throws Exception {
		assertEquals(BatchStatus.FAILED, previous.getStatus());
		JobExecution restart = this.jobRepository.createJobExecution(this.jobInstance, new JobParameters(),
				new ExecutionContext());
		job.execute(restart);
		return restart;
	}

	private List<String> stepNames(JobExecution execution) {
		return execution.getStepExecutions().stream().map(StepExecution::getStepName).toList();
	}

	@Test
	void testBuildWithDeciderAtStart() throws JobInterruptedException {
		JobExecutionDecider decider = new JobExecutionDecider() {
			private int count = 0;

			@Override
			public FlowExecutionStatus decide(JobExecution jobExecution, @Nullable StepExecution stepExecution) {
				count++;
				return count < 2 ? new FlowExecutionStatus("ONGOING") : FlowExecutionStatus.COMPLETED;
			}
		};
		JobFlowBuilder builder = new JobBuilder("flow", jobRepository).start(decider);
		builder.on("COMPLETED").end().from(decider).on("*").to(step1).end();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(1, execution.getStepExecutions().size());
	}

	@Test
	void testBuildWithDeciderPriorityOnWildcardCount() throws JobInterruptedException {
		JobExecutionDecider decider = (jobExecution, stepExecution) -> new FlowExecutionStatus("COMPLETED_PARTIALLY");
		JobFlowBuilder builder = new JobBuilder("flow_priority", jobRepository).start(decider);
		builder.on("**").end();
		builder.on("*").fail();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
	}

	@Test
	void testBuildWithDeciderPriorityWithEqualWildcard() throws JobInterruptedException {
		JobExecutionDecider decider = (jobExecution, stepExecution) -> new FlowExecutionStatus("COMPLETED_PARTIALLY");
		JobFlowBuilder builder = new JobBuilder("flow_priority", jobRepository).start(decider);
		builder.on("COMPLETED*").end();
		builder.on("*").fail();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
	}

	@Test
	void testBuildWithDeciderPriority() throws JobInterruptedException {
		JobExecutionDecider decider = (jobExecution, stepExecution) -> new FlowExecutionStatus("COMPLETED_PARTIALLY");
		JobFlowBuilder builder = new JobBuilder("flow_priority", jobRepository).start(decider);
		builder.on("COMPLETED_PARTIALLY").end();
		builder.on("COMPLETED*").fail();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
	}

	@Test
	void testBuildWithWildcardDeciderPriority() throws JobInterruptedException {
		JobExecutionDecider decider = (jobExecution, stepExecution) -> new FlowExecutionStatus("COMPLETED_PARTIALLY");
		JobFlowBuilder builder = new JobBuilder("flow_priority", jobRepository).start(decider);
		builder.on("COMPLETED_?ARTIALLY").end();
		builder.on("COMPLETED_*ARTIALLY").fail();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
	}

	@Test
	void testBuildWithDeciderPrioritySubstringAndWildcard() throws JobInterruptedException {
		JobExecutionDecider decider = (jobExecution, stepExecution) -> new FlowExecutionStatus("CONTINUABLE");
		JobFlowBuilder builder = new JobBuilder("flow_priority", jobRepository).start(decider);
		builder.on("CONTINUABLE").end();
		builder.on("CONTIN*").fail();
		builder.build().preventRestart().build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
	}

	@Test
	void testBuildWithIntermediateSimpleJob() throws JobInterruptedException {
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1);
		builder.on("COMPLETED").to(step2).end();
		builder.preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildWithIntermediateSimpleJobTwoSteps() throws JobInterruptedException {
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1).next(step2);
		builder.on("FAILED").to(step3).end();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().size());
	}

	@Test
	void testBuildWithCustomEndState() throws JobInterruptedException {
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1);
		builder.on("COMPLETED").end("FOO");
		builder.preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals("FOO", execution.getExitStatus().getExitCode());
		assertEquals(1, execution.getStepExecutions().size());
	}

	@Test
	void testBuildWithStop() throws JobInterruptedException {
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(step1);
		builder.on("COMPLETED").stop();
		builder.preventRestart();
		builder.build().execute(execution);
		assertEquals(BatchStatus.STOPPED, execution.getStatus());
		assertEquals("STOPPED", execution.getExitStatus().getExitCode());
		assertEquals(1, execution.getStepExecutions().size());
	}

	@Test
	void testBuildWithStopAndRestart() throws Exception {
		SimpleJobBuilder builder = new JobBuilder("flow", jobRepository).start(fails);
		builder.on("FAILED").stopAndRestart(step2);
		Job job = builder.build();
		job.execute(execution);
		assertEquals(BatchStatus.STOPPED, execution.getStatus());
		assertEquals(1, execution.getStepExecutions().size());

		JobParameters jobParameters = new JobParameters();
		execution = jobRepository.createJobExecution(jobInstance, jobParameters, new ExecutionContext());
		job.execute(execution);
		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(1, execution.getStepExecutions().size());
		assertEquals("step2", execution.getStepExecutions().iterator().next().getStepName());
	}

	@Test
	void testBuildWithJobScopedStep() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(JobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);
		JobParameters jobParameters = new JobParametersBuilder().addLong("chunkSize", 2L).toJobParameters();

		// when
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		// then
		assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());
	}

	@Test
	void testDuplicateStepNamesAreWarnedOnceForAJobDeclaredAsABean() {
		// given
		CapturingAppender appender = new CapturingAppender();
		appender.start();
		Logger logger = LoggerContext.getContext(false).getLogger(AbstractJob.class.getName());
		Level previousLevel = logger.getLevel();
		logger.setLevel(Level.WARN);
		logger.addAppender(appender);

		// when
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				DuplicateStepNamesConfiguration.class)) {

			// then
			assertEquals(
					List.of("Step name [step1] is used by more than one step in job [job]. "
							+ "Step names should be unique within a job: restart relies on them."),
					appender.warnings());
		}
		finally {
			logger.removeAppender(appender);
			logger.setLevel(previousLevel);
			appender.stop();
		}
	}

	@Configuration
	static class DuplicateStepNamesConfiguration {

		@Bean
		public Job job() throws Exception {
			SimpleFlow flow = new SimpleFlow("flow");
			flow.setStateTransitions(List.of(
					StateTransition.createStateTransition(new StepState("step0", new StepSupport("step1")), "step1"),
					StateTransition.createStateTransition(new StepState("step1", new StepSupport("step1")), "end0"),
					StateTransition.createEndStateTransition(new EndState(FlowExecutionStatus.COMPLETED, "end0"))));
			flow.afterPropertiesSet();
			// build() initializes the job, then the container initializes the bean again
			return new JobBuilder("job", new ResourcelessJobRepository()).start(flow).end().build();
		}

	}

	/** Collects the events logged by {@link AbstractJob}. */
	static class CapturingAppender extends AbstractAppender {

		private final List<LogEvent> events = new CopyOnWriteArrayList<>();

		CapturingAppender() {
			super("capturing", null, null, true, Property.EMPTY_ARRAY);
		}

		@Override
		public void append(LogEvent event) {
			this.events.add(event.toImmutable());
		}

		List<String> warnings() {
			return this.events.stream()
				.filter(event -> event.getLevel() == Level.WARN)
				.map(event -> event.getMessage().getFormattedMessage())
				.toList();
		}

	}

	@Test
	void testBuildWithJobScopedStepBoundToJobExecutionContext() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(
				JobScopedStepBoundToJobExecutionContextConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);

		// when
		JobExecution jobExecution = jobOperator.start(job, new JobParameters());

		// then
		assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());
		assertEquals("hello", jobExecution.getExecutionContext().getString("seen"));
	}

	@EnableBatchProcessing
	@Configuration
	@EnableJdbcJobRepository
	static class JobScopedStepBoundToJobExecutionContextConfiguration {

		@Bean
		public Step producer(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
			return new StepBuilder("producer", jobRepository).tasklet((contribution, chunkContext) -> {
				chunkContext.getStepContext()
					.getStepExecution()
					.getJobExecution()
					.getExecutionContext()
					.putString("value", "hello");
				return RepeatStatus.FINISHED;
			}, transactionManager).build();
		}

		@Bean
		@JobScope
		public Step consumer(JobRepository jobRepository, PlatformTransactionManager transactionManager,
				@Value("#{jobExecutionContext['value']}") @Nullable String value) {
			return new StepBuilder("consumer", jobRepository).tasklet((contribution, chunkContext) -> {
				chunkContext.getStepContext()
					.getStepExecution()
					.getJobExecution()
					.getExecutionContext()
					.putString("seen", String.valueOf(value));
				return RepeatStatus.FINISHED;
			}, transactionManager).build();
		}

		@Bean
		public Job job(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
			Step producer = producer(jobRepository, transactionManager);
			Step consumer = consumer(jobRepository, transactionManager, null);
			return new JobBuilder("job", jobRepository).flow(producer).next(consumer).build().build();
		}

		@Bean
		public DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().addScript(DatabaseType.HSQL.getProductSchemaDrop())
				.addScript(DatabaseType.HSQL.getProductSchema())
				.generateUniqueName(true)
				.build();
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

	}

	@EnableBatchProcessing
	@Configuration
	@EnableJdbcJobRepository
	static class JobConfiguration {

		@Bean
		@JobScope
		public Step step(JobRepository jobRepository, PlatformTransactionManager transactionManager,
				@Value("#{jobParameters['chunkSize']}") Integer chunkSize) {
			return new StepBuilder("step", jobRepository).<Integer, Integer>chunk(chunkSize, transactionManager)
				.reader(new ListItemReader<>(Arrays.asList(1, 2, 3, 4)))
				.writer(items -> {
				})
				.build();
		}

		@Bean
		public Job job(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
			Step step = step(jobRepository, transactionManager, null);
			return new JobBuilder("job", jobRepository).flow(step).build().build();
		}

		@Bean
		public DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().addScript(DatabaseType.HSQL.getProductSchemaDrop())
				.addScript(DatabaseType.HSQL.getProductSchema())
				.generateUniqueName(true)
				.build();
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

	}

	// FIXME work in the IDE but not on the command line
	@Disabled
	@Test
	public void testBuildSplitWithParallelFlow() throws InterruptedException, JobInterruptedException {
		CountDownLatch countDownLatch = new CountDownLatch(1);
		Step longExecutingStep = new StepBuilder("longExecutingStep", jobRepository).tasklet((stepContribution, b) -> {
			Thread.sleep(500L);
			return RepeatStatus.FINISHED;
		}, new ResourcelessTransactionManager()).build();

		Step interruptedStep = new StepBuilder("interruptedStep", jobRepository).tasklet((stepContribution, b) -> {
			stepContribution.getStepExecution().setTerminateOnly();
			return RepeatStatus.FINISHED;
		}, new ResourcelessTransactionManager()).build();

		Step nonExecutableStep = new StepBuilder("nonExecutableStep", jobRepository).tasklet((stepContribution, b) -> {
			countDownLatch.countDown();
			return RepeatStatus.FINISHED;
		}, new ResourcelessTransactionManager()).build();

		Flow twoStepFlow = new FlowBuilder<SimpleFlow>("twoStepFlow").start(longExecutingStep)
			.next(nonExecutableStep)
			.build();
		Flow interruptedFlow = new FlowBuilder<SimpleFlow>("interruptedFlow").start(interruptedStep).build();

		Flow splitFlow = new FlowBuilder<Flow>("splitFlow").split(new SimpleAsyncTaskExecutor())
			.add(interruptedFlow, twoStepFlow)
			.build();
		FlowJobBuilder jobBuilder = new JobBuilder("job", jobRepository).start(splitFlow).build();
		jobBuilder.preventRestart().build().execute(execution);

		boolean isExecutedNonExecutableStep = countDownLatch.await(1, TimeUnit.SECONDS);
		assertEquals(BatchStatus.STOPPED, execution.getStatus());
		Assertions.assertFalse(isExecutedNonExecutableStep);
	}

}
