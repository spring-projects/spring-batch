/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.support;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.AnnotationMethodResolver;

/**
 * @author Mark Fisher
 * @author Mahmoud Ben Hassine
 */
class AnnotationMethodResolverTests {

	@Test
	void singleAnnotation() {
		AnnotationMethodResolver resolver = new AnnotationMethodResolver(TestAnnotation.class);
		Method method = resolver.findMethod(SingleAnnotationTestBean.class);
		assertNotNull(method);
	}

	@Test
	void multipleAnnotations() {
		AnnotationMethodResolver resolver = new AnnotationMethodResolver(TestAnnotation.class);
		assertThrows(IllegalArgumentException.class, () -> resolver.findMethod(MultipleAnnotationTestBean.class));
	}

	@Test
	void noAnnotations() {
		AnnotationMethodResolver resolver = new AnnotationMethodResolver(TestAnnotation.class);
		Method method = resolver.findMethod(NoAnnotationTestBean.class);
		assertNull(method);
	}

	@Target(ElementType.METHOD)
	@Retention(RetentionPolicy.RUNTIME)
	private @interface TestAnnotation {

	}

	@SuppressWarnings("unused")
	private static class SingleAnnotationTestBean {

		@TestAnnotation
		public String upperCase(String s) {
			return s.toUpperCase();
		}

		public String lowerCase(String s) {
			return s.toLowerCase();
		}

	}

	private static class MultipleAnnotationTestBean {

		@TestAnnotation
		public String upperCase(String s) {
			return s.toUpperCase();
		}

		@TestAnnotation
		public String lowerCase(String s) {
			return s.toLowerCase();
		}

	}

	@SuppressWarnings("unused")
	private static class NoAnnotationTestBean {

		public String upperCase(String s) {
			return s.toUpperCase();
		}

		String lowerCase(String s) {
			return s.toLowerCase();
		}

	}

}
