/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import org.springframework.beans.PropertyValue;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

/**
 * @author Dan Garrette
 * @author Taeik Lim
 * @since 2.0.1
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 */
@Deprecated(since = "6.0", forRemoval = true)
public abstract class BeanDefinitionUtils {

	private BeanDefinitionUtils() {
	}

	/**
	 * @param beanName a bean definition name
	 * @param propertyName the name of the property
	 * @param beanFactory a {@link BeanFactory}
	 * @return The {@link PropertyValue} for the property of the bean. Search parent
	 * hierarchy if necessary. Return null if none is found.
	 */
	public static PropertyValue getPropertyValue(String beanName, String propertyName,
			ConfigurableListableBeanFactory beanFactory) {
		return beanFactory.getMergedBeanDefinition(beanName).getPropertyValues().getPropertyValue(propertyName);
	}

	/**
	 * @param beanName a bean definition name
	 * @param attributeName the name of the property
	 * @param beanFactory a {@link BeanFactory}
	 * @return The value for the attribute of the bean. Search parent hierarchy if
	 * necessary. Return null if none is found.
	 */
	public static Object getAttribute(String beanName, String attributeName,
			ConfigurableListableBeanFactory beanFactory) {
		return beanFactory.getMergedBeanDefinition(beanName).getAttribute(attributeName);
	}

}
