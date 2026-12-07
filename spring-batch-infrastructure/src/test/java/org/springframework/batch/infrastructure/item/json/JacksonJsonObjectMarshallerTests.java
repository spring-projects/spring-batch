/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.json.JacksonJsonObjectMarshaller;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mahmoud Ben Hassine
 */
class JacksonJsonObjectMarshallerTests {

	@Test
	void testJsonMarshalling() {
		// given
		JacksonJsonObjectMarshaller<Foo> jsonObjectMarshaller = new JacksonJsonObjectMarshaller<>();

		// when
		String foo = jsonObjectMarshaller.marshal(new Foo(1, "foo"));

		// then
		assertEquals("{\"id\":1,\"name\":\"foo\"}", foo);
	}

	public static class Foo {

		private int id;

		private String name;

		public Foo(int id, String name) {
			this.id = id;
			this.name = name;
		}

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

	}

}
