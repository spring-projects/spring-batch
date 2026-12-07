/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.person;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.samples.file.patternmatching.Address;

import org.jspecify.annotations.Nullable;

/**
 * Custom class that contains logic that would normally be contained in {@link ItemReader}
 * and {@link ItemWriter}.
 *
 * @author tomas.slanina
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class PersonService {

	private static final int GENERATION_LIMIT = 10;

	private int generatedCounter = 0;

	private int processedCounter = 0;

	public @Nullable Person getData() {
		if (generatedCounter >= GENERATION_LIMIT) {
			return null;
		}

		Person person = new Person();
		Address address = new Address();
		Child child = new Child();
		List<Child> children = new ArrayList<>(1);

		children.add(child);

		person.setFirstName("John" + generatedCounter);
		person.setAge(20 + generatedCounter);
		address.setCity("Johnsville" + generatedCounter);
		child.setName("Little Johny" + generatedCounter);

		person.setAddress(address);
		person.setChildren(children);

		generatedCounter++;

		return person;
	}

	/*
	 * Badly designed method signature which accepts multiple implicitly related arguments
	 * instead of a single Person argument.
	 */
	public void processPerson(String name, String city) {
		processedCounter++;
	}

	public int getReturnedCount() {
		return generatedCounter;
	}

	public int getReceivedCount() {
		return processedCounter;
	}

}
