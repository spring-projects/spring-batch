/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

import jakarta.validation.Validator;

import org.springframework.util.Assert;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

/**
 * A {@link ValidatingItemProcessor} that uses the Bean Validation API (JSR-303) to
 * validate items.
 *
 * @param <T> type of items to validate
 * @author Mahmoud Ben Hassine
 * @since 4.1
 */
public class BeanValidatingItemProcessor<T> extends ValidatingItemProcessor<T> {

	private final Validator validator;

	/**
	 * Create a new instance of {@link BeanValidatingItemProcessor} with the default
	 * configuration.
	 */
	public BeanValidatingItemProcessor() {
		try (LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean()) {
			localValidatorFactoryBean.afterPropertiesSet();
			this.validator = localValidatorFactoryBean.getValidator();
		}
	}

	/**
	 * Create a new instance of {@link BeanValidatingItemProcessor}.
	 * @param localValidatorFactoryBean used to configure the Bean Validation validator
	 */
	public BeanValidatingItemProcessor(LocalValidatorFactoryBean localValidatorFactoryBean) {
		Assert.notNull(localValidatorFactoryBean, "localValidatorFactoryBean must not be null");
		this.validator = localValidatorFactoryBean.getValidator();
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		SpringValidatorAdapter springValidatorAdapter = new SpringValidatorAdapter(this.validator);
		SpringValidator<T> springValidator = new SpringValidator<>();
		springValidator.setValidator(springValidatorAdapter);
		springValidator.afterPropertiesSet();
		setValidator(springValidator);
		super.afterPropertiesSet();
	}

}
