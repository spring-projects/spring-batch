/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Generic configuration for testing {@link ItemReader} implementations which read data
 * from database. Uses a common test context and HSQLDB database.
 *
 * @author Thomas Risberg
 * @author Mahmoud Ben Hassine
 */
@SpringJUnitConfig(locations = "classpath:data-source-context.xml")
abstract class AbstractGenericDataSourceItemReaderIntegrationTests
		extends AbstractDataSourceItemReaderIntegrationTests {

}
