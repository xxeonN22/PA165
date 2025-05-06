package cz.fi.muni.pa165.player.util;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.player.data.Player;

import java.math.BigDecimal;

public class PlayerDataFactory {

    public static Player createPlayer(String firstName, String lastName, Long teamId, PlayerPosition position, int strength, BigDecimal marketValue) {
        return Player.builder()
                .firstName(firstName)
                .lastName(lastName)
                .teamId(teamId)
                .position(position)
                .strength(strength)
                .marketValue(marketValue)
                .build();
    }
}