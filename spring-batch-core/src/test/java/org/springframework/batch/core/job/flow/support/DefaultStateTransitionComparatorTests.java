/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Comparator;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.flow.State;
import org.springframework.batch.core.job.flow.StateSupport;

class DefaultStateTransitionComparatorTests {

	private final State state = new StateSupport("state1");

	private final Comparator<StateTransition> comparator = new DefaultStateTransitionComparator();

	@Test
	void testSimpleOrderingEqual() {
		StateTransition transition = StateTransition.createStateTransition(state, "CONTIN???LE", "start");
		assertEquals(0, comparator.compare(transition, transition));
	}

	@Test
	void testSimpleOrderingMoreGeneral() {
		StateTransition generic = StateTransition.createStateTransition(state, "CONTIN???LE", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTINUABLE", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testSimpleOrderingMostGeneral() {
		StateTransition generic = StateTransition.createStateTransition(state, "*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTINUABLE", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testSubstringAndWildcard() {
		StateTransition generic = StateTransition.createStateTransition(state, "CONTIN*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTINUABLE", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testSimpleOrderingMostToNextGeneral() {
		StateTransition generic = StateTransition.createStateTransition(state, "*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "C?", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testSimpleOrderingAdjacent() {
		StateTransition generic = StateTransition.createStateTransition(state, "CON*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CON?", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByNumberOfGenericWildcards() {
		StateTransition generic = StateTransition.createStateTransition(state, "*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "**", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByNumberOfSpecificWildcards() {
		StateTransition generic = StateTransition.createStateTransition(state, "CONTI??ABLE", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTI?UABLE", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByLengthWithAsteriskEquality() {
		StateTransition generic = StateTransition.createStateTransition(state, "CON*", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTINUABLE*", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByLengthWithWildcardEquality() {
		StateTransition generic = StateTransition.createStateTransition(state, "CON??", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CONTINUABLE??", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByAlphaWithAsteriskEquality() {
		StateTransition generic = StateTransition.createStateTransition(state, "DOG**", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CAT**", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testOrderByAlphaWithWildcardEquality() {
		StateTransition generic = StateTransition.createStateTransition(state, "DOG??", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CAT??", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

	@Test
	void testPriorityOrderingWithAlphabeticComparison() {
		StateTransition generic = StateTransition.createStateTransition(state, "DOG", "start");
		StateTransition specific = StateTransition.createStateTransition(state, "CAT", "start");
		assertEquals(1, comparator.compare(specific, generic));
		assertEquals(-1, comparator.compare(generic, specific));
	}

}
