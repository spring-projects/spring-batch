/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.redis.example;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * @author Hyunwoo Jung
 */
public class Person implements Serializable {

	@Serial
	private static final long serialVersionUID = 2396556853218591048L;

	private long id;

	private String name;

	public Person(long id, String name) {
		this.id = id;
		this.name = name;
	}

	public long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		Person person = (Person) o;
		return id == person.id && Objects.equals(name, person.name);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name);
	}

	@Override
	public String toString() {
		return "Person{id=" + id + ", name=" + name + "}";
	}

}
