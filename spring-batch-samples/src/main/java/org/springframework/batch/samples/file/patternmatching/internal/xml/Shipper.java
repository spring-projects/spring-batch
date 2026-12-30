/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.xml;

/**
 * An XML shipper.
 * <p>
 * This is a complex type.
 */
public class Shipper {

	private String name;

	private double perOunceRate;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getPerOunceRate() {
		return perOunceRate;
	}

	public void setPerOunceRate(double perOunceRate) {
		this.perOunceRate = perOunceRate;
	}

}
