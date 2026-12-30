/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.sample;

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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		long temp;
		temp = Double.doubleToLongBits(perOunceRate);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Shipper other = (Shipper) obj;
		if (name == null) {
			if (other.name != null)
				return false;
		}
		else if (!name.equals(other.name))
			return false;
		if (Double.doubleToLongBits(perOunceRate) != Double.doubleToLongBits(other.perOunceRate))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Shipper [name=" + name + ", perOunceRate=" + perOunceRate + "]";
	}

}
