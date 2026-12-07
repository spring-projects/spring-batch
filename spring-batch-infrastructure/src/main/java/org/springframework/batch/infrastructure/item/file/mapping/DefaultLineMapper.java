/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.infrastructure.item.file.transform.LineTokenizer;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

/**
 * Two-phase {@link LineMapper} implementation consisting of tokenization of the line into
 * {@link FieldSet} followed by mapping to item. If finer grained control of exceptions is
 * needed, the {@link LineMapper} interface should be implemented directly.
 *
 * @author Robert Kasanicky
 * @author Lucas Ward
 * @param <T> type of the item
 */
public class DefaultLineMapper<T> implements LineMapper<T>, InitializingBean {

	private @Nullable LineTokenizer tokenizer;

	private @Nullable FieldSetMapper<T> fieldSetMapper;

	@SuppressWarnings("DataFlowIssue")
	@Override
	public T mapLine(String line, int lineNumber) throws Exception {
		return fieldSetMapper.mapFieldSet(tokenizer.tokenize(line));
	}

	public void setLineTokenizer(LineTokenizer tokenizer) {
		this.tokenizer = tokenizer;
	}

	public void setFieldSetMapper(FieldSetMapper<T> fieldSetMapper) {
		this.fieldSetMapper = fieldSetMapper;
	}

	@Override
	public void afterPropertiesSet() {
		Assert.state(tokenizer != null, "The LineTokenizer must be set");
		Assert.state(fieldSetMapper != null, "The FieldSetMapper must be set");
	}

}
