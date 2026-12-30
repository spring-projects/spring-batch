/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data.builder;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.data.MongoCursorItemReader;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.mock;

/**
 * Test class for {@link MongoCursorItemReaderBuilder}.
 *
 * @author Mahmoud Ben Hassine
 */
class MongoCursorItemReaderBuilderTests {

	@Test
	void testBuild() {
		// given
		MongoTemplate template = mock();
		Class<String> targetType = String.class;
		Query query = mock();
		Sort sort = Sort.by(Sort.Direction.DESC, "name");
		int batchSize = 100;
		int limit = 10000;
		Duration maxTime = Duration.ofSeconds(1);

		// when
		MongoCursorItemReader<String> reader = new MongoCursorItemReaderBuilder<String>().name("reader")
			.template(template)
			.targetType(targetType)
			.query(query)
			.sort(sort)
			.batchSize(batchSize)
			.limit(limit)
			.maxTime(maxTime)
			.build();

		// then
		Assertions.assertEquals(template, ReflectionTestUtils.getField(reader, "template"));
		Assertions.assertEquals(targetType, ReflectionTestUtils.getField(reader, "targetType"));
		Assertions.assertEquals(query, ReflectionTestUtils.getField(reader, "query"));
		Assertions.assertEquals(sort, ReflectionTestUtils.getField(reader, "sort"));
		Assertions.assertEquals(batchSize, ReflectionTestUtils.getField(reader, "batchSize"));
		Assertions.assertEquals(limit, ReflectionTestUtils.getField(reader, "limit"));
		Assertions.assertEquals(maxTime, ReflectionTestUtils.getField(reader, "maxTime"));
	}

	@Test
	@SuppressWarnings("removal")
	void testBuildWithDeprecatedSorts() {
		// given
		MongoTemplate template = mock();

		// when
		MongoCursorItemReader<String> reader = new MongoCursorItemReaderBuilder<String>().name("reader")
			.template(template)
			.targetType(String.class)
			.jsonQuery("{ }")
			.sorts(Map.of("name", Sort.Direction.DESC))
			.build();

		// then
		Assertions.assertEquals(Sort.by(Sort.Direction.DESC, "name"), ReflectionTestUtils.getField(reader, "sort"));
	}

	@Test
	void testBuildWithQueryNoSorts() {
		// given
		MongoTemplate template = mock();
		Class<String> targetType = String.class;
		Query query = mock();
		int batchSize = 100;
		int limit = 10000;
		Duration maxTime = Duration.ofSeconds(1);

		// when & then
		Assertions.assertDoesNotThrow(() -> new MongoCursorItemReaderBuilder<String>().name("reader")
			.template(template)
			.targetType(targetType)
			.query(query)
			.batchSize(batchSize)
			.limit(limit)
			.maxTime(maxTime)
			.build());
	}

	@Test
	void testBuildWithJsonQueryNoSorts() {
		// given
		MongoTemplate template = mock();
		Class<String> targetType = String.class;
		String jsonQuery = "{ }";
		int batchSize = 100;
		int limit = 10000;
		Duration maxTime = Duration.ofSeconds(1);

		// when & then
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> new MongoCursorItemReaderBuilder<String>().name("reader")
					.template(template)
					.targetType(targetType)
					.jsonQuery(jsonQuery)
					.batchSize(batchSize)
					.limit(limit)
					.maxTime(maxTime)
					.build());
	}

}
