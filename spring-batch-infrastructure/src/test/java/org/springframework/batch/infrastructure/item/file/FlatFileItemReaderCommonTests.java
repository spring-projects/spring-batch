/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import org.springframework.batch.infrastructure.item.AbstractItemStreamItemReaderTests;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

/**
 * Tests for {@link FlatFileItemReader}.
 */
public class FlatFileItemReaderCommonTests extends AbstractItemStreamItemReaderTests {

	private static final String FOOS = "1 \n 2 \n 3 \n 4 \n 5 \n";

	@Override
	protected ItemReader<Foo> getItemReader() throws Exception {
		Resource resource = new ByteArrayResource(FOOS.getBytes());
		LineMapper<Foo> fooLineMapper = (line, lineNumber) -> {
			Foo foo = new Foo();
			foo.setValue(Integer.parseInt(line.trim()));
			return foo;
		};
		FlatFileItemReader<Foo> tested = new FlatFileItemReader<>(fooLineMapper);
		tested.setResource(resource);
		tested.setSaveState(true);
		return tested;
	}

	@Override
	protected void pointToEmptyInput(ItemReader<Foo> tested) throws Exception {
		FlatFileItemReader<Foo> reader = (FlatFileItemReader<Foo>) tested;
		reader.close();

		reader.setResource(new ByteArrayResource("".getBytes()));

		reader.open(new ExecutionContext());

	}

}
