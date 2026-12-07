/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.ReflectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @since 2.2.6
 */
class ReflectionUtilsTests {

	@Test
	void testFindAnnotatedMethod() {
		Set<Method> methods = ReflectionUtils.findMethod(AnnotatedClass.class, Transactional.class);
		assertEquals(1, methods.size());
		assertEquals("toString", methods.iterator().next().getName());
	}

	@Test
	void testFindNoAnnotatedMethod() {
		Set<Method> methods = ReflectionUtils.findMethod(AnnotatedClass.class, Autowired.class);
		assertEquals(0, methods.size());
	}

	@Test
	void testFindAnnotatedMethodHierarchy() {
		Set<Method> methods = ReflectionUtils.findMethod(AnnotatedSubClass.class, Transactional.class);
		assertEquals(2, methods.size());

		boolean toStringFound = false;
		boolean methodOneFound = false;

		Iterator<Method> iterator = methods.iterator();

		String name = iterator.next().getName();

		if (name.equals("toString")) {
			toStringFound = true;
		}
		else if (name.equals("methodOne")) {
			methodOneFound = true;
		}

		name = iterator.next().getName();

		if (name.equals("toString")) {
			toStringFound = true;
		}
		else if (name.equals("methodOne")) {
			methodOneFound = true;
		}

		assertTrue(toStringFound && methodOneFound);
	}

	public static class AnnotatedClass {

		public void methodOne() {
		}

		@Override
		@Transactional
		public String toString() {
			return "AnnotatedClass";
		}

	}

	public static class AnnotatedSubClass extends AnnotatedClass {

		@Override
		@Transactional
		public void methodOne() {
		}

	}

}
