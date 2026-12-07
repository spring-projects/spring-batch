/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.annotation;

import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;

import org.springframework.aop.framework.ProxyFactory;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Test class for {@link BatchObservabilityBeanPostProcessor}.
 *
 * @author Sanghyuk Jung
 */
class BatchObservabilityBeanPostProcessorTests {

	private final DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();

	private final ObservationRegistry observationRegistry = ObservationRegistry.create();

	private final BatchObservabilityBeanPostProcessor postProcessor = new BatchObservabilityBeanPostProcessor();

	@Test
	void observationRegistryShouldBeSetOnJobOperator() {
		// given
		this.beanFactory.registerSingleton("observationRegistry", this.observationRegistry);
		this.postProcessor.postProcessBeanFactory(this.beanFactory);
		TaskExecutorJobOperator jobOperator = new TaskExecutorJobOperator();

		// when
		this.postProcessor.postProcessAfterInitialization(jobOperator, "jobOperator");

		// then
		assertSame(this.observationRegistry, ReflectionTestUtils.getField(jobOperator, "observationRegistry"));
	}

	@Test
	void observationRegistryShouldBeSetOnProxiedJobOperator() {
		// given
		this.beanFactory.registerSingleton("observationRegistry", this.observationRegistry);
		this.postProcessor.postProcessBeanFactory(this.beanFactory);
		TaskExecutorJobOperator target = new TaskExecutorJobOperator();
		ProxyFactory proxyFactory = new ProxyFactory();
		proxyFactory.setTarget(target);
		proxyFactory.setProxyTargetClass(false);
		proxyFactory.addInterface(JobOperator.class);
		Object jobOperator = proxyFactory.getProxy();

		// when
		this.postProcessor.postProcessAfterInitialization(jobOperator, "jobOperator");

		// then
		assertSame(this.observationRegistry, ReflectionTestUtils.getField(target, "observationRegistry"));
	}

}
