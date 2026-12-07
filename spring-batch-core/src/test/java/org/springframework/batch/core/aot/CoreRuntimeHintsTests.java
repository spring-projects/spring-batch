/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.aot;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.aot.hint.predicate.RuntimeHintsPredicates.reflection;
import static org.springframework.aot.hint.predicate.RuntimeHintsPredicates.resource;

class CoreRuntimeHintsTests {

	@Test
	void mongoDbHintsAreRegistered() {
		RuntimeHints runtimeHints = new RuntimeHints();
		new CoreRuntimeHints().registerHints(runtimeHints, getClass().getClassLoader());

		Stream<String> mongoDbResources = Stream.of("org/springframework/batch/core/schema-mongodb.jsonl",
				"org/springframework/batch/core/schema-mongodb.js",
				"org/springframework/batch/core/schema-drop-mongodb.jsonl",
				"org/springframework/batch/core/schema-drop-mongodb.js");
		mongoDbResources.forEach(path -> assertThat(runtimeHints).matches(resource().forResource(path)));
		Stream<Class<?>> persistenceTypes = Stream.of(
				org.springframework.batch.core.repository.persistence.ExecutionContext.class,
				org.springframework.batch.core.repository.persistence.ExitStatus.class,
				org.springframework.batch.core.repository.persistence.JobExecution.class,
				org.springframework.batch.core.repository.persistence.JobInstance.class,
				org.springframework.batch.core.repository.persistence.JobParameter.class,
				org.springframework.batch.core.repository.persistence.StepExecution.class);
		persistenceTypes.forEach(type -> assertThat(runtimeHints).matches(reflection().onType(type)
			.withMemberCategories(MemberCategory.ACCESS_DECLARED_FIELDS, MemberCategory.ACCESS_PUBLIC_FIELDS,
					MemberCategory.INVOKE_DECLARED_CONSTRUCTORS, MemberCategory.INVOKE_DECLARED_METHODS,
					MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS, MemberCategory.INVOKE_PUBLIC_METHODS)));
	}

}
