/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.annotation;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;

/**
 * Bean factory post processor that configures the autowire candidate resolver that
 * supports the annotations used to late bind values to job and step scoped beans, such as
 * {@link JobParameter}.
 *
 * @author Yanming Zhou
 * @author Mahmoud Ben Hassine
 * @since 6.1
 */
public class LateBindingBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

	@Override
	public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
		if (beanFactory instanceof DefaultListableBeanFactory dlbf) {
			dlbf.setAutowireCandidateResolver(
					new LateBindingAutowireCandidateResolver(dlbf.getAutowireCandidateResolver()));
		}
	}

}
