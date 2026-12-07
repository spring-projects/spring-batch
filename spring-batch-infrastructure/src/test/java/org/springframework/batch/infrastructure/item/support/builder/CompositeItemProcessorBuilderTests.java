/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.support.CompositeItemProcessor;
import org.springframework.batch.infrastructure.item.support.builder.CompositeItemProcessorBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * @author Glenn Renfro
 * @author Drummond Dawson
 */
@ExtendWith(MockitoExtension.class)
class CompositeItemProcessorBuilderTests {

	@Mock
	private ItemProcessor<Object, Object> processor1;

	@Mock
	private ItemProcessor<Object, Object> processor2;

	private List<ItemProcessor<Object, Object>> processors;

	@BeforeEach
	void setup() {
		this.processors = new ArrayList<>();
		this.processors.add(processor1);
		this.processors.add(processor2);
	}

	@Test
	void testTransform() throws Exception {
		Object item = new Object();
		Object itemAfterFirstTransformation = new Object();
		Object itemAfterSecondTransformation = new Object();
		CompositeItemProcessor<Object, Object> composite = new CompositeItemProcessorBuilder<>()
			.delegates(this.processors)
			.build();

		when(processor1.process(item)).thenReturn(itemAfterFirstTransformation);
		when(processor2.process(itemAfterFirstTransformation)).thenReturn(itemAfterSecondTransformation);

		assertSame(itemAfterSecondTransformation, composite.process(item));
	}

	@Test
	void testTransformVarargs() throws Exception {
		Object item = new Object();
		Object itemAfterFirstTransformation = new Object();
		Object itemAfterSecondTransformation = new Object();
		CompositeItemProcessor<Object, Object> composite = new CompositeItemProcessorBuilder<>()
			.delegates(this.processor1, this.processor2)
			.build();

		when(processor1.process(item)).thenReturn(itemAfterFirstTransformation);
		when(processor2.process(itemAfterFirstTransformation)).thenReturn(itemAfterSecondTransformation);

		assertSame(itemAfterSecondTransformation, composite.process(item));
	}

	@Test
	void testNullOrEmptyDelegates() {
		validateExceptionMessage(new CompositeItemProcessorBuilder<>().delegates(new ArrayList<>()),
				"The delegates list must have one or more delegates.");
		validateExceptionMessage(new CompositeItemProcessorBuilder<>().delegates(),
				"The delegates list must have one or more delegates.");
		validateExceptionMessage(new CompositeItemProcessorBuilder<>(), "A list of delegates is required.");
	}

	private void validateExceptionMessage(CompositeItemProcessorBuilder<?, ?> builder, String message) {
		Exception exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals(message, exception.getMessage());
	}

}
