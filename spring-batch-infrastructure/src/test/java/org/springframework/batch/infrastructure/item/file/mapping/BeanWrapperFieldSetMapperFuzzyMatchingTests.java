/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.NotWritablePropertyException;
import org.springframework.validation.BindException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BeanWrapperFieldSetMapperFuzzyMatchingTests {

	@Test
	void testFuzzyMatchingWithKeyCandidateCollision() {
		BeanWrapperFieldSetMapper<GreenBean> mapper = new BeanWrapperFieldSetMapper<>();
		mapper.setStrict(true);
		mapper.setTargetType(GreenBean.class);
		DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
		String[] names = { "brown", "green", "great", "groin", "braun" };
		lineTokenizer.setNames(names);
		assertThrows(NotWritablePropertyException.class,
				() -> mapper.mapFieldSet(lineTokenizer.tokenize("brown,green,great,groin,braun")));
	}

	@Test
	void testFuzzyMatchingWithLowerLimit() throws BindException {
		BeanWrapperFieldSetMapper<GreenBean> mapper = new BeanWrapperFieldSetMapper<>();
		mapper.setDistanceLimit(0);
		mapper.setStrict(false);
		mapper.setTargetType(GreenBean.class);
		DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
		String[] names = { "brown", "green", "great", "groin", "braun" };
		lineTokenizer.setNames(names);
		GreenBean bean = mapper.mapFieldSet(lineTokenizer.tokenize("brown,green,great,groin,braun"));
		assertEquals("green", bean.getGreen());
	}

	@Test
	void testFuzzyMatchingWithPropertyCollision() throws BindException {
		BeanWrapperFieldSetMapper<BlueBean> mapper = new BeanWrapperFieldSetMapper<>();
		mapper.setStrict(true);
		mapper.setTargetType(BlueBean.class);
		DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
		String[] names = { "blue" };
		lineTokenizer.setNames(names);
		BlueBean bean = mapper.mapFieldSet(lineTokenizer.tokenize("blue"));
		// An exact match always wins...
		assertEquals("blue", bean.getBlue());
		assertNull(bean.getBleu());
	}

	public static class GreenBean {

		private String green;

		public String getGreen() {
			return green;
		}

		public void setGreen(String green) {
			this.green = green;
		}

	}

	public static class BlueBean {

		private String blue;

		private String bleu;

		public String getBleu() {
			return bleu;
		}

		public void setBleu(String bleu) {
			this.bleu = bleu;
		}

		public String getBlue() {
			return blue;
		}

		public void setBlue(String blue) {
			this.blue = blue;
		}

	}

}
