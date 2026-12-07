/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.annotation;

import io.micrometer.observation.ObservationRegistry;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.batch.core.job.AbstractJob;
import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
import org.springframework.batch.core.step.AbstractStep;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

/**
 * Bean post processor that configures observable batch artifacts (typically jobs and
 * steps) with a Micrometer's observation registry.
 *
 * @author Mahmoud Ben Hassine
 * @author Sanghyuk Jung
 * @since 5.0
 */
public class BatchObservabilityBeanPostProcessor implements BeanFactoryPostProcessor, BeanPostProcessor {

	private static final Log LOGGER = LogFactory.getLog(BatchObservabilityBeanPostProcessor.class);

	private @Nullable ConfigurableListableBeanFactory beanFactory;

	@Override
	public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
		this.beanFactory = beanFactory;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (this.beanFactory == null) {
			LOGGER.debug("BeanFactory is not initialized, skipping observation registry injection");
			return bean;
		}
		try {
			Object target = AopProxyUtils.getSingletonTarget(bean);
			if (target == null) {
				target = bean;
			}
			if (target instanceof AbstractJob || target instanceof AbstractStep
					|| target instanceof TaskExecutorJobOperator) {
				ObservationRegistry observationRegistry = this.beanFactory.getBean(ObservationRegistry.class);
				if (target instanceof AbstractJob job) {
					job.setObservationRegistry(observationRegistry);
				}
				if (target instanceof AbstractStep step) {
					step.setObservationRegistry(observationRegistry);
				}
				if (target instanceof TaskExecutorJobOperator operator) {
					operator.setObservationRegistry(observationRegistry);
				}
			}
		}
		catch (NoSuchBeanDefinitionException e) {
			LOGGER.debug("No Micrometer observation registry found, defaulting to ObservationRegistry.NOOP");
		}
		return bean;
	}

}
