/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.xml;

import java.util.Date;
import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * An XML order.
 * <p>
 * This is a complex type.
 */
public class Order {

	private Customer customer;

	private Date date;

	private List<LineItem> lineItems;

	private Shipper shipper;

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public @Nullable Date getDate() {
		return date != null ? new Date(date.getTime()) : null;
	}

	public void setDate(Date date) {
		this.date = date != null ? new Date(date.getTime()) : null;
	}

	public List<LineItem> getLineItems() {
		return lineItems;
	}

	public void setLineItems(List<LineItem> lineItems) {
		this.lineItems = lineItems;
	}

	public Shipper getShipper() {
		return shipper;
	}

	public void setShipper(Shipper shipper) {
		this.shipper = shipper;
	}

	@Override
	public String toString() {
		return "Order [customer=" + customer + ", date=" + date + ", lineItems=" + lineItems + "]";
	}

}
