/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.football;

/**
 * Interface for writing {@link Player} objects to arbitrary output.
 */
public interface PlayerDao {

	void savePlayer(Player player);

}
