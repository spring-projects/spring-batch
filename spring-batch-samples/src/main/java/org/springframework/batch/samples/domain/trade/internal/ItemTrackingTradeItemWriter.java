/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.domain.trade.internal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.samples.domain.trade.Trade;
import org.springframework.jdbc.core.simple.JdbcClient;

public class ItemTrackingTradeItemWriter implements ItemWriter<Trade> {

	private final List<Trade> items = new ArrayList<>();

	private String writeFailureISIN;

	private JdbcClient jdbcClient;

	public void setDataSource(DataSource dataSource) {
		jdbcClient = JdbcClient.create(dataSource);
	}

	public void setWriteFailureISIN(String writeFailureISIN) {
		this.writeFailureISIN = writeFailureISIN;
	}

	public List<Trade> getItems() {
		return items;
	}

	@Override
	public void write(Chunk<? extends Trade> items) throws Exception {
		List<Trade> newItems = new ArrayList<>();

		for (Trade t : items) {
			if (t.getIsin().equals(this.writeFailureISIN)) {
				throw new IOException("write failed");
			}

			newItems.add(t);

			if (jdbcClient != null) {
				jdbcClient.sql("UPDATE TRADE set VERSION=? where ID=? and version=?")
					.params(t.getVersion() + 1, t.getId(), t.getVersion())
					.update();
			}
		}

		this.items.addAll(newItems);
	}

}
