/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSet;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.infrastructure.item.file.transform.PassThroughFieldExtractor;

/**
 * @author Dan Garrette
 * @since 2.0
 */
class PassThroughFieldExtractorTests {

	@Test
	void testExtractString() {
		PassThroughFieldExtractor<String> extractor = new PassThroughFieldExtractor<>();
		Object[] result = extractor.extract("abc");
		assertArrayEquals(new Object[] { "abc" }, result);
	}

	@Test
	void testExtractArray() {
		PassThroughFieldExtractor<String[]> extractor = new PassThroughFieldExtractor<>();
		Object[] result = extractor.extract(new String[] { "a", "b", null, "d" });
		assertArrayEquals(new Object[] { "a", "b", null, "d" }, result);
	}

	@Test
	void testExtractFieldSet() {
		PassThroughFieldExtractor<FieldSet> extractor = new PassThroughFieldExtractor<>();
		Object[] result = extractor.extract(new DefaultFieldSet(new String[] { "a", "b", "", "d" }));
		assertArrayEquals(new Object[] { "a", "b", "", "d" }, result);
	}

	@Test
	void testExtractCollection() {
		PassThroughFieldExtractor<List<String>> extractor = new PassThroughFieldExtractor<>();
		Object[] result = extractor.extract(Arrays.asList("a", "b", null, "d"));
		assertArrayEquals(new Object[] { "a", "b", null, "d" }, result);
	}

	@Test
	void testExtractMap() {
		PassThroughFieldExtractor<Map<String, String>> extractor = new PassThroughFieldExtractor<>();
		Map<String, String> map = new LinkedHashMap<>();
		map.put("A", "a");
		map.put("B", "b");
		map.put("C", null);
		map.put("D", "d");
		Object[] result = extractor.extract(map);
		assertArrayEquals(new Object[] { "a", "b", null, "d" }, result);
	}

}
