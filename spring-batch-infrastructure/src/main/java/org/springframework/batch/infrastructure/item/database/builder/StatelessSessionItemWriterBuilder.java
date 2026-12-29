/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.builder;

import org.hibernate.SessionFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.database.StatelessSessionItemWriter;
import org.springframework.batch.infrastructure.item.database.StatelessSessionItemWriter.Mode;
import org.springframework.util.Assert;

/**
 * A builder for the {@link StatelessSessionItemWriter}.
 *
 * @author Philippe Marschall
 * @since 6.1
 * @see StatelessSessionItemWriter
 */
public class StatelessSessionItemWriterBuilder<T> {

	private @Nullable SessionFactory sessionFactory;

	private Mode mode = Mode.INSERT;

	/**
	 * The Hibnerate {@link SessionFactory} to obtain an entity manager from. Required.
	 * @param sessionFactory the {@link SessionFactory}
	 * @return this instance for method chaining
	 * @see StatelessSessionItemWriter#StatelessSessionItemWriter(SessionFactory)
	 */
	public StatelessSessionItemWriterBuilder<T> sessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;

		return this;
	}

	/**
	 * Set the operating {@link Mode} to be applied by this writer. Defaults to
	 * {@link Mode#INSERT}.
	 * @param mode the mode to be used.
	 * @return The current instance of the builder
	 * @see StatelessSessionItemWriter#setMode(Mode)
	 */
	public StatelessSessionItemWriterBuilder<T> mode(Mode mode) {
		this.mode = mode;

		return this;
	}

	/**
	 * Returns a fully built {@link StatelessSessionItemWriter}.
	 * @return the writer
	 */
	public StatelessSessionItemWriter<T> build() {
		Assert.state(this.sessionFactory != null, "SessionFactory must be provided");
		Assert.state(this.mode != null, "Mode must be provided");

		StatelessSessionItemWriter<T> writer = new StatelessSessionItemWriter<>(this.sessionFactory);
		writer.setMode(this.mode);

		return writer;
	}

}
