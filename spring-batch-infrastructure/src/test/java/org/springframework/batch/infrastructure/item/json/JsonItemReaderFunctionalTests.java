/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ParseException;
import org.springframework.batch.infrastructure.item.json.builder.JsonItemReaderBuilder;
import org.springframework.batch.infrastructure.item.json.domain.Trade;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Mahmoud Ben Hassine
 */
abstract class JsonItemReaderFunctionalTests {

	protected abstract JsonObjectReader<Trade> getJsonObjectReader();

	protected abstract Class<? extends Exception> getJsonParsingException();

	@Test
	void testJsonReading() throws Exception {
		JsonItemReader<Trade> itemReader = new JsonItemReaderBuilder<Trade>().jsonObjectReader(getJsonObjectReader())
			.resource(new ClassPathResource("org/springframework/batch/infrastructure/item/json/trades.json"))
			.name("tradeJsonItemReader")
			.build();

		itemReader.open(new ExecutionContext());

		Trade trade = itemReader.read();
		assertNotNull(trade);
		assertEquals("123", trade.getIsin());
		assertEquals("foo", trade.getCustomer());
		assertEquals(new BigDecimal("1.2"), trade.getPrice());
		assertEquals(1, trade.getQuantity());

		trade = itemReader.read();
		assertNotNull(trade);
		assertEquals("456", trade.getIsin());
		assertEquals("bar", trade.getCustomer());
		assertEquals(new BigDecimal("1.4"), trade.getPrice());
		assertEquals(2, trade.getQuantity());

		trade = itemReader.read();
		assertNotNull(trade);
		assertEquals("789", trade.getIsin());
		assertEquals("foobar", trade.getCustomer());
		assertEquals(new BigDecimal("1.6"), trade.getPrice());
		assertEquals(3, trade.getQuantity());

		trade = itemReader.read();
		assertNotNull(trade);
		assertEquals("100", trade.getIsin());
		assertEquals("barfoo", trade.getCustomer());
		assertEquals(new BigDecimal("1.8"), trade.getPrice());
		assertEquals(4, trade.getQuantity());

		trade = itemReader.read();
		assertNull(trade);
	}

	@Test
	void testEmptyResource() throws Exception {
		JsonItemReader<Trade> itemReader = new JsonItemReaderBuilder<Trade>().jsonObjectReader(getJsonObjectReader())
			.resource(new ByteArrayResource("[]".getBytes()))
			.name("tradeJsonItemReader")
			.build();

		itemReader.open(new ExecutionContext());

		Trade trade = itemReader.read();
		assertNull(trade);
	}

	@Test
	void testInvalidResourceFormat() {
		// given
		JsonItemReader<Trade> itemReader = new JsonItemReaderBuilder<Trade>().jsonObjectReader(getJsonObjectReader())
			.resource(new ByteArrayResource("{}, {}".getBytes()))
			.name("tradeJsonItemReader")
			.build();

		// when
		final Exception expectedException = assertThrows(ItemStreamException.class,
				() -> itemReader.open(new ExecutionContext()));

		// then
		assertEquals("Failed to initialize the reader", expectedException.getMessage());
		assertTrue(expectedException.getCause() instanceof IllegalStateException);
	}

	@Test
	void testInvalidResourceContent() {
		// given
		JsonItemReader<Trade> itemReader = new JsonItemReaderBuilder<Trade>().jsonObjectReader(getJsonObjectReader())
			.resource(new ByteArrayResource("[{]".getBytes()))
			.name("tradeJsonItemReader")
			.build();
		itemReader.open(new ExecutionContext());

		// when
		final Exception expectedException = assertThrows(ParseException.class, itemReader::read);

		// then
		assertTrue(getJsonParsingException().isInstance(expectedException.getCause()));
	}

	@Test
	void testJumpToItem() throws Exception {
		// given
		JsonItemReader<Trade> itemReader = new JsonItemReaderBuilder<Trade>().jsonObjectReader(getJsonObjectReader())
			.resource(new ClassPathResource("org/springframework/batch/infrastructure/item/json/trades.json"))
			.name("tradeJsonItemReader")
			.build();
		itemReader.open(new ExecutionContext());

		// when
		itemReader.jumpToItem(3);

		// then
		Trade trade = itemReader.read();
		assertNotNull(trade);
		assertEquals("100", trade.getIsin());
		assertEquals("barfoo", trade.getCustomer());
		assertEquals(new BigDecimal("1.8"), trade.getPrice());
		assertEquals(4, trade.getQuantity());
	}

}
