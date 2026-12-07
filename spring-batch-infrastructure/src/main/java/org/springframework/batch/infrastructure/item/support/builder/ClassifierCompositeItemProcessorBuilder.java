/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.support.ClassifierCompositeItemProcessor;
import org.springframework.classify.Classifier;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified {@link ClassifierCompositeItemProcessor}.
 *
 * @author Glenn Renfro
 * @since 4.0
 */
public class ClassifierCompositeItemProcessorBuilder<I, O> {

	private @Nullable Classifier<? super I, ItemProcessor<?, ? extends O>> classifier;

	/**
	 * Establishes the classifier that will determine which {@link ItemProcessor} to use.
	 * @param classifier the classifier to set
	 * @return this instance for method chaining
	 * @see ClassifierCompositeItemProcessor#setClassifier(Classifier)
	 */
	public ClassifierCompositeItemProcessorBuilder<I, O> classifier(
			Classifier<? super I, ItemProcessor<?, ? extends O>> classifier) {
		this.classifier = classifier;

		return this;
	}

	/**
	 * Returns a fully constructed {@link ClassifierCompositeItemProcessor}.
	 * @return a new {@link ClassifierCompositeItemProcessor}
	 */
	public ClassifierCompositeItemProcessor<I, O> build() {
		Assert.notNull(classifier, "A classifier is required.");

		ClassifierCompositeItemProcessor<I, O> processor = new ClassifierCompositeItemProcessor<>();
		processor.setClassifier(this.classifier);
		return processor;
	}

}
