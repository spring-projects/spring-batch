/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.aopalliance.intercept.MethodInvocation;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.infrastructure.support.MethodInvoker;
import org.springframework.batch.infrastructure.support.MethodInvokerUtils;
import org.springframework.batch.infrastructure.support.SimpleMethodInvoker;

public class StepListenerMethodInterceptorTests {

	MethodInvokerMethodInterceptor interceptor;

	private final TestClass testClass = new TestClass();

	@Test
	void testNormalCase() throws Throwable {

		Map<String, Set<MethodInvoker>> invokerMap = new HashMap<>();
		for (Method method : TestClass.class.getMethods()) {
			invokerMap.put(method.getName(), asSet(new SimpleMethodInvoker(testClass, method)));
		}
		interceptor = new MethodInvokerMethodInterceptor(invokerMap);
		interceptor.invoke(new StubMethodInvocation(TestClass.class.getMethod("method1")));
		assertEquals(1, testClass.method1Count);
		interceptor.invoke(new StubMethodInvocation(TestClass.class.getMethod("method2")));
		assertEquals(1, testClass.method2Count);
	}

	@Test
	void testMultipleInvokersPerName() throws Throwable {

		Map<String, Set<MethodInvoker>> invokerMap = new HashMap<>();
		Set<MethodInvoker> invokers = asSet(MethodInvokerUtils.getMethodInvokerByName(testClass, "method1", false));
		invokers.add(MethodInvokerUtils.getMethodInvokerByName(testClass, "method2", false));
		invokerMap.put("method1", invokers);
		interceptor = new MethodInvokerMethodInterceptor(invokerMap);
		interceptor.invoke(new StubMethodInvocation(TestClass.class.getMethod("method1")));
		assertEquals(1, testClass.method1Count);
		interceptor.invoke(new StubMethodInvocation(TestClass.class.getMethod("method2")));
		assertEquals(1, testClass.method2Count);
	}

	@Test
	void testExitStatusReturn() throws Throwable {
		Map<String, Set<MethodInvoker>> invokerMap = new HashMap<>();
		Set<MethodInvoker> invokers = asSet(MethodInvokerUtils.getMethodInvokerByName(testClass, "method3", false));
		invokers.add(MethodInvokerUtils.getMethodInvokerByName(testClass, "method3", false));
		invokerMap.put("method3", invokers);
		interceptor = new MethodInvokerMethodInterceptor(invokerMap);
		assertEquals(ExitStatus.COMPLETED,
				interceptor.invoke(new StubMethodInvocation(TestClass.class.getMethod("method3"))));
	}

	public Set<MethodInvoker> asSet(MethodInvoker methodInvoker) {
		Set<MethodInvoker> invokerSet = new HashSet<>();
		invokerSet.add(methodInvoker);
		return invokerSet;
	}

	@SuppressWarnings("unused")
	private static class TestClass {

		int method1Count = 0;

		int method2Count = 0;

		int method3Count = 0;

		public void method1() {
			method1Count++;
		}

		public void method2() {
			method2Count++;
		}

		public ExitStatus method3() {
			method3Count++;
			return ExitStatus.COMPLETED;
		}

	}

	@SuppressWarnings("unused")
	private static class StubMethodInvocation implements MethodInvocation {

		Method method;

		Object[] args;

		public StubMethodInvocation(Method method, Object... args) {
			this.method = method;
			this.args = args;
		}

		@Override
		public Method getMethod() {
			return method;
		}

		@Override
		public @Nullable Object[] getArguments() {
			return null;
		}

		@Override
		public @Nullable AccessibleObject getStaticPart() {
			return null;
		}

		@Override
		public @Nullable Object getThis() {
			return null;
		}

		@Override
		public @Nullable Object proceed() throws Throwable {
			return null;
		}

	}

}
