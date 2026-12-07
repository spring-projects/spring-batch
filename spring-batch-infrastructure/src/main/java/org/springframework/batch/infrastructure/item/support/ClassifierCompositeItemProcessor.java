/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.classify.Classifier;
import org.springframework.classify.ClassifierSupport;

/**
 * Calls one of a collection of ItemProcessors, based on a router pattern implemented
 * through the provided {@link Classifier}.
 * <p>
 * Note the user is responsible for injecting a {@link Classifier} that returns an
 * ItemProcessor that conforms to the declared input and output types.
 *
 * @author Jimmy Praet
 * @since 3.0
 */
public class ClassifierCompositeItemProcessor<I, O> implements ItemProcessor<I, O> {

	private Classifier<? super I, ItemProcessor<?, ? extends O>> classifier = new ClassifierSupport<>(null);

	/**
	 * Establishes the classifier that will determine which {@link ItemProcessor} to use.
	 * @param classifier the {@link Classifier} to set
	 */
	public void setClassifier(Classifier<? super I, ItemProcessor<?, ? extends O>> classifier) {
		this.classifier = classifier;
	}

	/**
	 * Delegates to injected {@link ItemProcessor} instances according to the
	 * classification by the {@link Classifier}.
	 */
	@Override
	public @Nullable O process(I item) throws Exception {
		return processItem(classifier.classify(item), item);
	}

	/*
	 * Helper method to work around wildcard capture compiler error: see
	 * https://docs.oracle.com/javase/tutorial/java/generics/capture.html The method
	 * process(capture#4-of ?) in the type ItemProcessor<capture#4-of ?,capture#5-of ?
	 * extends O> is not applicable for the arguments (I)
	 */
	@SuppressWarnings("unchecked")
	private <T> @Nullable O processItem(ItemProcessor<T, ? extends O> processor, I input) throws Exception {
		return processor.process((T) input);
	}

}
