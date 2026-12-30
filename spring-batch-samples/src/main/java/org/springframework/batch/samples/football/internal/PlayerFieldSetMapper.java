/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.football.internal;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.football.Player;

public class PlayerFieldSetMapper implements FieldSetMapper<Player> {

	@Override
	public @Nullable Player mapFieldSet(FieldSet fs) {

		if (fs == null) {
			return null;
		}

		Player player = new Player();
		player.setId(fs.readString("ID"));
		player.setLastName(fs.readString("lastName"));
		player.setFirstName(fs.readString("firstName"));
		player.setPosition(fs.readString("position"));
		player.setDebutYear(fs.readInt("debutYear"));
		player.setBirthYear(fs.readInt("birthYear"));

		return player;
	}

}
