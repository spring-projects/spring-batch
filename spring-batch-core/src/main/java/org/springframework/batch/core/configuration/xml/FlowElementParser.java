/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import java.util.Collection;

import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Element;

/**
 * Internal parser for the &lt;flow/&gt; elements inside a job.
 *
 * @see JobParser
 * @author Dave Syer
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 *
 */
@Deprecated(since = "6.0", forRemoval = true)
public class FlowElementParser {

	private static final String ID_ATTR = "id";

	private static final String REF_ATTR = "parent";

	/**
	 * Parse the flow and turn it into a list of transitions.
	 * @param element The &lt;flow/gt; element to parse.
	 * @param parserContext The parser context for the bean factory.
	 * @return a collection of bean definitions for
	 * {@link org.springframework.batch.core.job.flow.support.StateTransition} instances
	 * objects.
	 */
	public Collection<BeanDefinition> parse(Element element, ParserContext parserContext) {

		String refAttribute = element.getAttribute(REF_ATTR);
		String idAttribute = element.getAttribute(ID_ATTR);

		BeanDefinitionBuilder stateBuilder = BeanDefinitionBuilder
			.genericBeanDefinition("org.springframework.batch.core.job.flow.support.state.FlowState");

		AbstractBeanDefinition flowDefinition = new GenericBeanDefinition();
		flowDefinition.setParentName(refAttribute);
		MutablePropertyValues propertyValues = flowDefinition.getPropertyValues();
		propertyValues.addPropertyValue("name", idAttribute);
		stateBuilder.addConstructorArgValue(flowDefinition);
		stateBuilder.addConstructorArgValue(idAttribute);
		return InlineFlowParser.getNextElements(parserContext, stateBuilder.getBeanDefinition(), element);

	}

}
