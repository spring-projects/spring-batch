/*
 * Copyright 2025-present the original author or authors.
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
package org.springframework.batch.core.launch.support;

import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.converter.JobParametersConverter;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.springframework.batch.core.launch.support.ExitCodeMapper.JVM_EXITCODE_COMPLETED;
import static org.springframework.batch.core.launch.support.ExitCodeMapper.JVM_EXITCODE_GENERIC_ERROR;

/**
 * Tests for {@link CommandLineJobOperator}.
 *
 * @author Mahmoud Ben Hassine
 * @author Yejeong Ham
 * @author Cheolhwan Ihn
 */
class CommandLineJobOperatorTests {

	private final JobOperator jobOperator = mock();

	private final JobRepository jobRepository = mock();

	private final JobRegistry jobRegistry = mock();

	private final JobParametersConverter jobParametersConverter = mock();

	private final ExitCodeMapper exitCodeMapper = spy(new SimpleJvmExitCodeMapper());

	private CommandLineJobOperator commandLineJobOperator;

	@BeforeEach
	void setUp() {
		commandLineJobOperator = new CommandLineJobOperator(jobOperator, jobRepository, jobRegistry);
		commandLineJobOperator.setJobParametersConverter(jobParametersConverter);
		commandLineJobOperator.setExitCodeMapper(exitCodeMapper);
	}

	@Test
	void start() throws Exception {
		// given
		String jobName = "job";
		Properties parameters = new Properties();
		Job job = mock();
		JobParameters jobParameters = mock();
		JobExecution jobExecution = mock();
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(job);
		Mockito.when(jobParametersConverter.getJobParameters(parameters)).thenReturn(jobParameters);
		Mockito.when(jobOperator.start(job, jobParameters)).thenReturn(jobExecution);
		Mockito.when(jobExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.start(jobName, parameters);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobRegistry).getJob(jobName);
		Mockito.verify(jobParametersConverter).getJobParameters(parameters);
		Mockito.verify(jobOperator).start(job, jobParameters);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void startNextInstance() throws Exception {
		// given
		String jobName = "job";
		Job job = mock();
		JobExecution jobExecution = mock();
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(job);
		Mockito.when(jobOperator.startNextInstance(job)).thenReturn(jobExecution);
		Mockito.when(jobExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.startNextInstance(jobName);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobRegistry).getJob(jobName);
		Mockito.verify(jobOperator).startNextInstance(job);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void stop() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.stop(jobExecution)).thenReturn(true);

		// when
		int exitCode = this.commandLineJobOperator.stop(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobOperator).stop(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void restart() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		JobExecution restartedExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.FAILED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.restart(jobExecution)).thenReturn(restartedExecution);
		Mockito.when(restartedExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.restart(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobOperator).restart(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void restartJobExecutionStopped() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		JobExecution restartedExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.STOPPED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.restart(jobExecution)).thenReturn(restartedExecution);
		Mockito.when(restartedExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.restart(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobOperator).restart(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void restartJobExecutionNotFailed() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);

		// when
		int exitCode = this.commandLineJobOperator.restart(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).restart(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void abandon() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		JobExecution abandonedExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.STOPPED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.abandon(jobExecution)).thenReturn(abandonedExecution);
		Mockito.when(abandonedExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.abandon(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobOperator).abandon(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void abandonJobExecutionNotStopped() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);

		// when
		int exitCode = this.commandLineJobOperator.abandon(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).abandon(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void parseWithParameterContainingEqualsSign() {
		// given
		List<String> jobParameters = List.of("url=http://example.com?id=123");

		// when
		Properties properties = CommandLineJobOperator.parse(jobParameters);

		// then
		Assertions.assertEquals(1, properties.size());
		Assertions.assertEquals("http://example.com?id=123", properties.get("url"));
	}

	@Test
	void parseWithMultipleParameters() {
		// given
		List<String> jobParameters = List.of("name=test", "count=10");

		// when
		Properties properties = CommandLineJobOperator.parse(jobParameters);

		// then
		Assertions.assertEquals(2, properties.size());
		Assertions.assertEquals("test", properties.get("name"));
		Assertions.assertEquals("10", properties.get("count"));
	}

	@Test
	void parseWithParameterContainingMultipleEqualsSign() {
		// given
		List<String> jobParameters = List.of("url=http://example.com?id=123&name=test");

		// when
		Properties properties = CommandLineJobOperator.parse(jobParameters);

		// then
		Assertions.assertEquals(1, properties.size());
		Assertions.assertEquals("http://example.com?id=123&name=test", properties.get("url"));
	}

	@Test
	void parseWithInvalidParameter() {
		// given
		List<String> jobParameters = List.of("invalidParam");

		// when
		Properties properties = CommandLineJobOperator.parse(jobParameters);

		// then
		Assertions.assertTrue(properties.isEmpty());
	}

	@Test
	void recover() {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		JobExecution recoveredExecution = mock();
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.recover(jobExecution)).thenReturn(recoveredExecution);
		Mockito.when(recoveredExecution.getExitStatus()).thenReturn(ExitStatus.COMPLETED);

		// when
		int exitCode = this.commandLineJobOperator.recover(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_COMPLETED, exitCode);
		Mockito.verify(jobOperator).recover(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.COMPLETED.getExitCode());
	}

	@Test
	void startJobNotFound() throws Exception {
		// given
		String jobName = "unknownJob";
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.start(jobName, new Properties());

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).start(Mockito.any(Job.class), Mockito.any(JobParameters.class));
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void startExceptionThrown() throws Exception {
		// given
		String jobName = "job";
		Properties parameters = new Properties();
		Job job = mock();
		JobParameters jobParameters = mock();
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(job);
		Mockito.when(jobParametersConverter.getJobParameters(parameters)).thenReturn(jobParameters);
		Mockito.when(jobOperator.start(job, jobParameters)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.start(jobName, parameters);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).start(job, jobParameters);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void startNextInstanceJobNotFound() throws Exception {
		// given
		String jobName = "unknownJob";
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.startNextInstance(jobName);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).startNextInstance(Mockito.any(Job.class));
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void startNextInstanceExceptionThrown() throws Exception {
		// given
		String jobName = "job";
		Job job = mock();
		Mockito.when(jobRegistry.getJob(jobName)).thenReturn(job);
		Mockito.when(jobOperator.startNextInstance(job)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.startNextInstance(jobName);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).startNextInstance(job);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void stopSignalNotSent() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.stop(jobExecution)).thenReturn(false);

		// when
		int exitCode = this.commandLineJobOperator.stop(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void stopJobExecutionNotFound() throws Exception {
		// given
		long jobExecutionId = 1;
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.stop(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).stop(Mockito.any());
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void stopExceptionThrown() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.stop(jobExecution)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.stop(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).stop(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void restartJobExecutionNotFound() throws Exception {
		// given
		long jobExecutionId = 1;
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.restart(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).restart(Mockito.any());
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void restartExceptionThrown() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.FAILED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.restart(jobExecution)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.restart(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).restart(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void abandonJobExecutionNotFound() throws Exception {
		// given
		long jobExecutionId = 1;
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.abandon(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).abandon(Mockito.any());
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void abandonExceptionThrown() throws Exception {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobExecution.getStatus()).thenReturn(BatchStatus.STOPPED);
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.abandon(jobExecution)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.abandon(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).abandon(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void recoverJobExecutionNotFound() {
		// given
		long jobExecutionId = 1;
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(null);

		// when
		int exitCode = this.commandLineJobOperator.recover(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator, Mockito.never()).recover(Mockito.any());
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

	@Test
	void recoverExceptionThrown() {
		// given
		long jobExecutionId = 1;
		JobExecution jobExecution = mock();
		Mockito.when(jobRepository.getJobExecution(jobExecutionId)).thenReturn(jobExecution);
		Mockito.when(jobOperator.recover(jobExecution)).thenThrow(new RuntimeException("error"));

		// when
		int exitCode = this.commandLineJobOperator.recover(jobExecutionId);

		// then
		Assertions.assertEquals(JVM_EXITCODE_GENERIC_ERROR, exitCode);
		Mockito.verify(jobOperator).recover(jobExecution);
		Mockito.verify(exitCodeMapper).intValue(ExitStatus.FAILED.getExitCode());
	}

}
