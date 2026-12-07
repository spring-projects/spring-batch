/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.football.internal;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.batch.samples.football.PlayerSummary;
import org.springframework.jdbc.core.RowMapper;

/**
 * RowMapper used to map a ResultSet to a {@link PlayerSummary}
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public class PlayerSummaryRowMapper implements RowMapper<PlayerSummary> {

	@Override
	public PlayerSummary mapRow(ResultSet rs, int rowNum) throws SQLException {

		PlayerSummary summary = new PlayerSummary();

		summary.setId(rs.getString(1));
		summary.setYear(rs.getInt(2));
		summary.setCompletes(rs.getInt(3));
		summary.setAttempts(rs.getInt(4));
		summary.setPassingYards(rs.getInt(5));
		summary.setPassingTd(rs.getInt(6));
		summary.setInterceptions(rs.getInt(7));
		summary.setRushes(rs.getInt(8));
		summary.setRushYards(rs.getInt(9));
		summary.setReceptions(rs.getInt(10));
		summary.setReceptionYards(rs.getInt(11));
		summary.setTotalTd(rs.getInt(12));

		return summary;
	}

}
