/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

/**
 * @author Philippe Marschall
 */
class StatelessSessionCursorItemReaderCommonTests extends AbstractDatabaseItemStreamItemReaderTests {

	private EntityManagerFactory entityManagerFactory;

	@AfterEach
	protected void tearDown() throws Exception {
		this.entityManagerFactory.close();
		super.tearDown();
	}

	@Override
	protected ItemReader<Foo> getItemReader() throws Exception {
		LocalContainerEntityManagerFactoryBean factoryBean = new LocalContainerEntityManagerFactoryBean();
		factoryBean.setDataSource(getDataSource());
		factoryBean.setPersistenceUnitName("foo");
		factoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		factoryBean.afterPropertiesSet();
		this.entityManagerFactory = factoryBean.getObject();
		var sessionFactory = this.entityManagerFactory.unwrap(SessionFactory.class);

		String jpqlQuery = "from Foo order by id";
		StatelessSessionCursorItemReader<Foo> itemReader = new StatelessSessionCursorItemReader<>(sessionFactory,
				Foo.class);
		itemReader.setQueryString(jpqlQuery);
		itemReader.afterPropertiesSet();
		itemReader.setSaveState(true);
		return itemReader;
	}

	@Override
	protected void pointToEmptyInput(ItemReader<Foo> tested) throws Exception {
		StatelessSessionCursorItemReader<Foo> reader = (StatelessSessionCursorItemReader<Foo>) tested;
		reader.close();
		reader.setQueryString("from Foo foo where foo.id = -1");
		reader.afterPropertiesSet();
		reader.open(new ExecutionContext());
	}

}
