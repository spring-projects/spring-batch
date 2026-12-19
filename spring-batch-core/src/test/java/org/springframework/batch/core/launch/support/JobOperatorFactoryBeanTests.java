/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.aop.Advisor;
import org.springframework.aop.framework.Advised;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.converter.JobParametersConverter;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.test.util.AopTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.interceptor.TransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

/**
 * Test class for {@link JobOperatorFactoryBean}.
 *
 * @author Mahmoud Ben Hassine
 */
class JobOperatorFactoryBeanTests {

	private final PlatformTransactionManager transactionManager = Mockito.mock();

	private final JobRepository jobRepository = Mockito.mock();

	private final JobRegistry jobRegistry = Mockito.mock();

	private final JobParametersConverter jobParametersConverter = Mockito.mock();

	@Test
	public void testJobOperatorCreation() throws Exception {
		// given
		JobOperatorFactoryBean jobOperatorFactoryBean = new JobOperatorFactoryBean();
		jobOperatorFactoryBean.setTransactionManager(this.transactionManager);
		jobOperatorFactoryBean.setJobRegistry(this.jobRegistry);
		jobOperatorFactoryBean.setJobRepository(this.jobRepository);
		jobOperatorFactoryBean.setJobParametersConverter(this.jobParametersConverter);
		jobOperatorFactoryBean.afterPropertiesSet();

		// when
		JobOperator jobOperator = jobOperatorFactoryBean.getObject();

		// then
		Assertions.assertNotNull(jobOperator);
		Object targetObject = AopTestUtils.getTargetObject(jobOperator);
		Assertions.assertInstanceOf(TaskExecutorJobOperator.class, targetObject);
		Assertions.assertEquals(this.transactionManager, getTransactionManagerSetOnJobOperator(jobOperator));
	}

	@Test
	public void testDefaultTransactionManagerConfiguration() throws Exception {
		// given
		JobOperatorFactoryBean jobOperatorFactoryBean = new JobOperatorFactoryBean();
		jobOperatorFactoryBean.setJobRegistry(this.jobRegistry);
		jobOperatorFactoryBean.setJobRepository(this.jobRepository);
		jobOperatorFactoryBean.setJobParametersConverter(this.jobParametersConverter);
		jobOperatorFactoryBean.afterPropertiesSet();

		// when
		JobOperator jobOperator = jobOperatorFactoryBean.getObject();

		// then
		Assertions.assertNotNull(jobOperator);
		Object targetObject = AopTestUtils.getTargetObject(jobOperator);
		Assertions.assertInstanceOf(TaskExecutorJobOperator.class, targetObject);
		Assertions.assertInstanceOf(ResourcelessTransactionManager.class,
				getTransactionManagerSetOnJobOperator(jobOperator));
	}

	@Test
	public void testCustomTransactionAttributesSource() throws Exception {
		// given
		TransactionAttributeSource transactionAttributeSource = Mockito.mock();
		JobOperatorFactoryBean jobOperatorFactoryBean = new JobOperatorFactoryBean();
		jobOperatorFactoryBean.setTransactionManager(this.transactionManager);
		jobOperatorFactoryBean.setJobRegistry(this.jobRegistry);
		jobOperatorFactoryBean.setJobRepository(this.jobRepository);
		jobOperatorFactoryBean.setJobParametersConverter(this.jobParametersConverter);
		jobOperatorFactoryBean.setTransactionAttributeSource(transactionAttributeSource);
		jobOperatorFactoryBean.afterPropertiesSet();

		// when
		JobOperator jobOperator = jobOperatorFactoryBean.getObject();

		// then
		Assertions.assertEquals(transactionAttributeSource,
				getTransactionAttributesSourceSetOnJobOperator(jobOperator));

	}

	@Test // GH-5722
	public void testDefaultTransactionAttributes() throws Exception {
		// given
		JobOperatorFactoryBean jobOperatorFactoryBean = new JobOperatorFactoryBean();
		jobOperatorFactoryBean.setTransactionManager(this.transactionManager);
		jobOperatorFactoryBean.setJobRegistry(this.jobRegistry);
		jobOperatorFactoryBean.setJobRepository(this.jobRepository);
		jobOperatorFactoryBean.setJobParametersConverter(this.jobParametersConverter);
		jobOperatorFactoryBean.afterPropertiesSet();
		JobOperator jobOperator = jobOperatorFactoryBean.getObject();

		// when
		jobOperator.stop(createJobExecution(BatchStatus.STARTED));
		jobOperator.abandon(createJobExecution(BatchStatus.STOPPED));
		jobOperator.recover(createJobExecution(BatchStatus.STARTED));

		// then
		Mockito.verify(this.transactionManager, Mockito.times(3)).getTransaction(Mockito.any());
	}

	private JobExecution createJobExecution(BatchStatus status) {
		JobExecution jobExecution = new JobExecution(1L, new JobInstance(1L, "job"), new JobParameters());
		jobExecution.setStatus(status);
		return jobExecution;
	}

	private PlatformTransactionManager getTransactionManagerSetOnJobOperator(JobOperator jobOperator) {
		for (Advisor advisor : ((Advised) jobOperator).getAdvisors()) {
			if (advisor.getAdvice() instanceof TransactionInterceptor transactionInterceptor) {
				return (PlatformTransactionManager) transactionInterceptor.getTransactionManager();
			}
		}
		return null;
	}

	private TransactionAttributeSource getTransactionAttributesSourceSetOnJobOperator(JobOperator jobOperator) {
		for (Advisor advisor : ((Advised) jobOperator).getAdvisors()) {
			if (advisor.getAdvice() instanceof TransactionInterceptor transactionInterceptor) {
				return transactionInterceptor.getTransactionAttributeSource();
			}
		}
		return null;
	}

}