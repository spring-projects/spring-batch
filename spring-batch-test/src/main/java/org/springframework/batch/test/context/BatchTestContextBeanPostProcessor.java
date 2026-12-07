/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * {@link BeanPostProcessor} implementation that injects a job bean into
 * {@link JobOperatorTestUtils} if there is a unique job bean.
 *
 * @author Henning Pöttker
 * @author Mahmoud Ben Hassine
 * @since 5.0
 */
@SuppressWarnings("removal")
public class BatchTestContextBeanPostProcessor implements BeanPostProcessor {

	private ObjectProvider<Job> jobProvider;

	private ObjectProvider<JobRepository> jobRepositoryProvider;

	private ObjectProvider<JobOperator> jobOperatorProvider;

	@Autowired
	public void setJobProvider(ObjectProvider<Job> jobProvider) {
		this.jobProvider = jobProvider;
	}

	@Autowired
	public void setJobRepositoryProvider(ObjectProvider<JobRepository> jobRepositoryProvider) {
		this.jobRepositoryProvider = jobRepositoryProvider;
	}

	@Autowired
	public void setJobOperatorProvider(ObjectProvider<JobOperator> jobOperatorProvider) {
		this.jobOperatorProvider = jobOperatorProvider;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof JobOperatorTestUtils jobOperatorTestUtils) {
			this.jobProvider.ifUnique(jobOperatorTestUtils::setJob);
			this.jobRepositoryProvider.ifUnique(jobOperatorTestUtils::setJobRepository);
			this.jobOperatorProvider.ifUnique(jobOperatorTestUtils::setJobOperator);
		}
		if (bean instanceof JobRepositoryTestUtils jobRepositoryTestUtils) {
			this.jobRepositoryProvider.ifUnique(jobRepositoryTestUtils::setJobRepository);
		}
		// TODO remove in 6.2 when JobLauncherTestUtils is removed
		if (bean instanceof JobLauncherTestUtils jobLauncherTestUtils) {
			this.jobProvider.ifUnique(jobLauncherTestUtils::setJob);
			this.jobRepositoryProvider.ifUnique(jobLauncherTestUtils::setJobRepository);
			this.jobOperatorProvider.ifUnique(jobLauncherTestUtils::setJobLauncher);
		}
		return bean;
	}

}
