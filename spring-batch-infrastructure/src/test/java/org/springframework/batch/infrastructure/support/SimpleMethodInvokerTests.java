/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.MethodInvoker;
import org.springframework.batch.infrastructure.support.SimpleMethodInvoker;
import org.springframework.util.Assert;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
class SimpleMethodInvokerTests {

	TestClass testClass;

	String value = "foo";

	@BeforeEach
	void setUp() {
		testClass = new TestClass();
	}

	@Test
	void testMethod() throws Exception {

		Method method = TestClass.class.getMethod("before");
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, method);
		methodInvoker.invokeMethod(value);
		assertTrue(testClass.beforeCalled);
	}

	@Test
	void testMethodByName() {

		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, "before", String.class);
		methodInvoker.invokeMethod(value);
		assertTrue(testClass.beforeCalled);
	}

	@Test
	void testMethodWithExecution() throws Exception {
		Method method = TestClass.class.getMethod("beforeWithArgument", String.class);
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, method);
		methodInvoker.invokeMethod(value);
		assertTrue(testClass.beforeCalled);
	}

	@Test
	void testMethodByNameWithExecution() {
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, "beforeWithArgument", String.class);
		methodInvoker.invokeMethod(value);
		assertTrue(testClass.beforeCalled);
	}

	@Test
	void testMethodWithTooManyArguments() throws Exception {
		Method method = TestClass.class.getMethod("beforeWithTooManyArguments", String.class, int.class);
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, method);
		assertThrows(IllegalArgumentException.class, () -> methodInvoker.invokeMethod(value));
		assertFalse(testClass.beforeCalled);
	}

	@Test
	void testMethodByNameWithTooManyArguments() {
		assertThrows(IllegalArgumentException.class,
				() -> new SimpleMethodInvoker(testClass, "beforeWithTooManyArguments", String.class));
	}

	@Test
	void testMethodWithArgument() {
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, "argumentTest", Object.class);
		methodInvoker.invokeMethod(new Object());
		assertTrue(testClass.argumentTestCalled);
	}

	@Test
	void testEquals() throws Exception {
		Method method = TestClass.class.getMethod("beforeWithArgument", String.class);
		MethodInvoker methodInvoker = new SimpleMethodInvoker(testClass, method);

		method = TestClass.class.getMethod("beforeWithArgument", String.class);
		MethodInvoker methodInvoker2 = new SimpleMethodInvoker(testClass, method);
		assertEquals(methodInvoker, methodInvoker2);
	}

	@SuppressWarnings("unused")
	private static class TestClass {

		boolean beforeCalled = false;

		boolean argumentTestCalled = false;

		public void before() {
			beforeCalled = true;
		}

		public void beforeWithArgument(String value) {
			beforeCalled = true;
		}

		public void beforeWithTooManyArguments(String value, int someInt) {
			beforeCalled = true;
		}

		public void argumentTest(Object object) {
			Assert.notNull(object, "Object must not be null");
			argumentTestCalled = true;
		}

	}

}
