/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.sample.books;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Simple domain object implied in an association with {@link Author}.
 *
 * @author Antoine Kapps
 * @author Mahmoud Ben Hassine
 */
@Entity
@Table(name = "T_BOOKS")
public class Book {

	@Id
	private int id;

	private String name;

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Book book = (Book) o;
		return id == book.id && Objects.equals(name, book.name);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name);
	}

}
