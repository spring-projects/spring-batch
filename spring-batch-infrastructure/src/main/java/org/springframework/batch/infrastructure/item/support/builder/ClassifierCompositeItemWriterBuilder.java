/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ClassifierCompositeItemWriter;
import org.springframework.classify.Classifier;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified ClassifierCompositeItemWriter.
 *
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 * @since 4.0
 */
public class ClassifierCompositeItemWriterBuilder<T> {

	private @Nullable Classifier<T, ItemWriter<? super T>> classifier;

	/**
	 * Establish the classifier to be used for the selection of which {@link ItemWriter}
	 * to use.
	 * @param classifier the classifier to set
	 * @return this instance for method chaining
	 * @see ClassifierCompositeItemWriter#setClassifier(Classifier)
	 */
	public ClassifierCompositeItemWriterBuilder<T> classifier(Classifier<T, ItemWriter<? super T>> classifier) {
		this.classifier = classifier;

		return this;
	}

	/**
	 * Returns a fully constructed {@link ClassifierCompositeItemWriter}.
	 * @return a new {@link ClassifierCompositeItemWriter}
	 */
	public ClassifierCompositeItemWriter<T> build() {
		Assert.notNull(classifier, "A classifier is required.");

		ClassifierCompositeItemWriter<T> writer = new ClassifierCompositeItemWriter<>();
		writer.setClassifier(this.classifier);
		return writer;
	}

}
