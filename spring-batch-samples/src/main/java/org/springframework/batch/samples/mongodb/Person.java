/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.mongodb;

public class Person {

	private String id;

	private String name;

	public Person() {
	}

	public Person(String name) {
		this.name = name;
	}

	public String getId() {
		return id;
	}

	// setter used for data binding if items to delete (with known IDs)
	// are read from a flat file for example
	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "Person{" + "id='" + id + '\'' + ", name='" + name + '\'' + '}';
	}

}
