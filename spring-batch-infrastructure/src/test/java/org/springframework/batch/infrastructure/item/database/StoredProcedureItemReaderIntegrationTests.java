/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.junit.jupiter.api.Disabled;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@Disabled("see FIXME in init-foo-schema.sql")
@SpringJUnitConfig(locations = "classpath:data-source-context.xml")
public class StoredProcedureItemReaderIntegrationTests extends AbstractDataSourceItemReaderIntegrationTests {

	@Override
	protected ItemReader<Foo> createItemReader() {
		StoredProcedureItemReader<Foo> reader = new StoredProcedureItemReader<>(dataSource, "read_foos",
				new FooRowMapper());
		reader.setVerifyCursorPosition(false);
		return reader;
	}

}
