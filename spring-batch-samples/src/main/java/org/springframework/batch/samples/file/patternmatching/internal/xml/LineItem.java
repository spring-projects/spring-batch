/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.xml;

/**
 * An XML line-item.
 * <p>
 * This is a complex type.
 */
public class LineItem {

	private String description;

	private double perUnitOunces;

	private double price;

	private int quantity;

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public double getPerUnitOunces() {
		return perUnitOunces;
	}

	public void setPerUnitOunces(double perUnitOunces) {
		this.perUnitOunces = perUnitOunces;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

}
