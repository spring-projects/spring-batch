/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;

class BeanWrapperFieldSetMapperConcurrentTests {

	@Test
	void testConcurrentUsage() throws Exception {
		final BeanWrapperFieldSetMapper<GreenBean> mapper = new BeanWrapperFieldSetMapper<>();
		mapper.setStrict(true);
		mapper.setTargetType(GreenBean.class);
		// mapper.setDistanceLimit(0);
		final DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
		String[] names = { "blue", "green" };
		lineTokenizer.setNames(names);

		ExecutorService executorService = Executors.newFixedThreadPool(5);
		Collection<Future<Boolean>> results = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Future<Boolean> result = executorService.submit(() -> {
				for (int i1 = 0; i1 < 10; i1++) {
					GreenBean bean = mapper.mapFieldSet(lineTokenizer.tokenize("blue,green"));
					assertEquals("green", bean.getGreen());
				}
				return true;
			});
			results.add(result);
		}
		for (Future<Boolean> future : results) {
			assertTrue(future.get());
		}
	}

	public static class GreenBean {

		private String green;

		private String blue;

		public String getBlue() {
			return blue;
		}

		public void setBlue(String blue) {
			this.blue = blue;
		}

		public String getGreen() {
			return green;
		}

		public void setGreen(String green) {
			this.green = green;
		}

	}

}
