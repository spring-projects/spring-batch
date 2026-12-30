/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.xml;

/**
 * An XML customer.
 * <p>
 * This is a complex type.
 */
public class Customer {

	private String name;

	private String address;

	private int age;

	private int moo;

	private int poo;

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getMoo() {
		return moo;
	}

	public void setMoo(int moo) {
		this.moo = moo;
	}

	public int getPoo() {
		return poo;
	}

	public void setPoo(int poo) {
		this.poo = poo;
	}

	@Override
	public String toString() {
		return "Customer [address=" + address + ", age=" + age + ", name=" + name + "]";
	}

}
