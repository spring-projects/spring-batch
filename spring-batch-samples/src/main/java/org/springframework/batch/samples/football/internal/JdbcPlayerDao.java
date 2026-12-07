/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.football.internal;

import javax.sql.DataSource;

import org.springframework.batch.samples.football.Player;
import org.springframework.batch.samples.football.PlayerDao;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * @author Lucas Ward
 *
 */
public class JdbcPlayerDao implements PlayerDao {

	public static final String INSERT_PLAYER = "INSERT into PLAYERS (player_id, last_name, first_name, pos, year_of_birth, year_drafted)"
			+ " values (:id, :lastName, :firstName, :position, :birthYear, :debutYear)";

	private NamedParameterJdbcOperations namedParameterJdbcTemplate;

	@Override
	public void savePlayer(Player player) {
		namedParameterJdbcTemplate.update(INSERT_PLAYER, new BeanPropertySqlParameterSource(player));
	}

	public void setDataSource(DataSource dataSource) {
		this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
	}

}
