/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import java.lang.reflect.Constructor;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.SimpleTypeConverter;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.util.Assert;

/**
 * This is a {@link FieldSetMapper} that supports Java records mapping (requires JKD 14 or
 * higher). It uses the record's canonical constructor to map components with the same
 * name as tokens in the {@link FieldSet}.
 *
 * @param <T> type of mapped items
 * @author Mahmoud Ben Hassine
 * @author Seungyong Hong
 * @author Yanming Zhou
 * @since 4.3
 */
public class RecordFieldSetMapper<T> implements FieldSetMapper<T> {

	private final SimpleTypeConverter typeConverter = new SimpleTypeConverter();

	private final Constructor<T> mappedConstructor;

	private final @Nullable String[] constructorParameterNames;

	private final Class<?>[] constructorParameterTypes;

	/**
	 * Create a new {@link RecordFieldSetMapper}.
	 * @param targetType type of mapped items
	 */
	public RecordFieldSetMapper(Class<T> targetType) {
		this(targetType, new DefaultConversionService());
	}

	/**
	 * Create a new {@link RecordFieldSetMapper}.
	 * @param targetType type of mapped items
	 * @param conversionService service to use to convert raw data to typed fields
	 */
	public RecordFieldSetMapper(Class<T> targetType, ConversionService conversionService) {
		this.typeConverter.setConversionService(conversionService);
		this.mappedConstructor = BeanUtils.getResolvableConstructor(targetType);
		if (this.mappedConstructor.getParameterCount() > 0) {
			this.constructorParameterNames = BeanUtils.getParameterNames(this.mappedConstructor);
			this.constructorParameterTypes = this.mappedConstructor.getParameterTypes();
		}
		else {
			this.constructorParameterNames = new String[0];
			this.constructorParameterTypes = new Class[0];
		}
	}

	@Override
	public T mapFieldSet(FieldSet fieldSet) {
		Assert.isTrue(fieldSet.getFieldCount() == this.constructorParameterNames.length,
				"Fields count must be equal to record components count");
		Assert.isTrue(fieldSet.hasNames(), "Field names must be specified");
		@Nullable Object[] args = new Object[this.constructorParameterNames.length];
		for (int i = 0; i < args.length; i++) {
			String name = this.constructorParameterNames[i];
			Class<?> type = this.constructorParameterTypes[i];
			Assert.notNull(name, "Constructor parameter names must not be null");
			Object converted = this.typeConverter.convertIfNecessary(fieldSet.readRawString(name), type);
			args[i] = converted;
		}
		return BeanUtils.instantiateClass(this.mappedConstructor, args);
	}

}
