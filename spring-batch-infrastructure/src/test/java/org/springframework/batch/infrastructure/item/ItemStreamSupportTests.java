/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactoryBean;

/**
 * @author Jimmy Praet
 */
public class ItemStreamSupportTests {

	private SimpleItemStreamSupport itemStream = new SimpleItemStreamSupport();

	@Test
	public void testDefaultName() {
		assertEquals("ItemStreamSupportTests.SimpleItemStreamSupport.foo", itemStream.getExecutionContextKey("foo"));
	}

	@Test
	public void testDefaultNameForCglibProxy() {
		ProxyFactoryBean proxyFactoryBean = new ProxyFactoryBean();
		proxyFactoryBean.setProxyTargetClass(true);
		proxyFactoryBean.setTarget(itemStream);
		itemStream = (SimpleItemStreamSupport) proxyFactoryBean.getObject();
		assertEquals("ItemStreamSupportTests.SimpleItemStreamSupport.foo", itemStream.getExecutionContextKey("foo"));
	}

	@Test
	public void testSetName() {
		itemStream.setName("name");
		assertEquals("name.foo", itemStream.getExecutionContextKey("foo"));
	}

	@Test
	public void testSetExecutionContextName() {
		itemStream.setExecutionContextName("name");
		assertEquals("name.foo", itemStream.getExecutionContextKey("foo"));
	}

	@Test
	public void testBeanName() {
		itemStream.setBeanName("beanName");
		assertEquals("beanName.foo", itemStream.getExecutionContextKey("foo"));
	}

	@Test
	public void testExplicitNameTakesPrecedenceOverBeanName() {
		itemStream.setName("explicitName");
		itemStream.setBeanName("beanName");
		assertEquals("explicitName.foo", itemStream.getExecutionContextKey("foo"));
	}

	public static class SimpleItemStreamSupport extends ItemStreamSupport {

	}

}