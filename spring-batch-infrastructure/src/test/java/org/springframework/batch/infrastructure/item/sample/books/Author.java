/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.sample.books;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Objects;

/**
 * Basic domain object with a lazy one-to-many association.
 *
 * @author Antoine Kapps
 * @author Mahmoud Ben Hassine
 */
@Entity
@Table(name = "T_AUTHORS")
public class Author {

	@Id
	private int id;

	@Basic
	private String name;

	@OneToMany
	@JoinColumn(name = "AUTHOR_ID")
	private List<Book> books;

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public List<Book> getBooks() {
		return books;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Author author = (Author) o;
		return id == author.id && Objects.equals(name, author.name) && Objects.equals(books, author.books);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name, books);
	}

}
