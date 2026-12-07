/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test;

import org.springframework.batch.core.job.SimpleJob;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * This class will specifically test the capabilities of {@link JobRepositoryTestUtils} to
 * test {@link SimpleJob}s.
 *
 * @author Dan Garrette
 * @since 2.0
 */
@SpringJUnitConfig(locations = "/jobs/sampleSimpleJob.xml")
class SampleSimpleJobTests extends AbstractSampleJobTests {

}
