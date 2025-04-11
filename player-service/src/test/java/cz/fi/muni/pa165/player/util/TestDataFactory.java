package cz.fi.muni.pa165.player.util;

import cz.fi.muni.pa165.api.playerService.PlayerPositionDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Manager;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.player.api.dto.UpsertPlayerRequestDto;

import java.math.BigDecimal;

public class TestDataFactory {

    public static final Long DEFAULT_PLAYER_ID = 1L;
    public static final Long DEFAULT_TEAM_ID = 2L;
    public static final Long DEFAULT_MANAGER_ID = 3L;
    public static final Long DEFAULT_LEAGUE_ID = 4L;

    public static Player createPlayerEntity() {
        return Player.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(BigDecimal.valueOf(9.5))
                .position(PlayerPosition.FORWARD)
                .strength(92)
                .team(createTeamEntityWithoutPlayers())
                .build();
    }

    public static Player createPlayerEntityWithId(Long id) {
        return createPlayerEntity().toBuilder().id(id).build();
    }

    public static UpsertPlayerRequestDto createPlayerRequestDto() {
        return UpsertPlayerRequestDto.builder()
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(BigDecimal.valueOf(9.5))
                .position(PlayerPositionDto.FORWARD)
                .strength(92)
                .build();
    }

    public static PlayerResponseDto createPlayerResponseDto() {
        return PlayerResponseDto.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(BigDecimal.valueOf(9.5))
                .position(PlayerPosition.FORWARD)
                .strength(92)
                .team(createTeamSimpleResponseDto())
                .build();
    }

    public static PlayerResponseDto createPlayerResponseDtoWith(Long id, String firstName, String lastName) {
        return PlayerResponseDto.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .marketValue(BigDecimal.valueOf(9.5))
                .position(PlayerPosition.FORWARD)
                .strength(92)
                .team(createTeamSimpleResponseDto())
                .build();
    }

    public static Team createTeamEntityWithoutPlayers() {
        return Team.builder()
                .id(DEFAULT_TEAM_ID)
                .name("Edmonton Oilers")
                .budget(BigDecimal.valueOf(120.0))
                .manager(createManagerEntity())
                .league(createLeagueEntity())
                .players(null)
                .build();
    }

    public static Manager createManagerEntity() {
        return Manager.builder()
                .id(DEFAULT_MANAGER_ID)
                .firstName("Jay")
                .lastName("Woodcroft")
                .userName("jaycoach")
                .email("jay@oilers.com")
                .role(UserRole.MANAGER)
                .build();
    }

    public static EuropeChampionsLeague createLeagueEntity() {
        return EuropeChampionsLeague.builder()
                .id(DEFAULT_LEAGUE_ID)
                .name("European Ice Hockey League")
                .country("Europe")
                .build();
    }

    public static TeamSimpleResponseDto createTeamSimpleResponseDto() {
        return TeamSimpleResponseDto.builder()
                .id(DEFAULT_TEAM_ID)
                .name("Edmonton Oilers")
                .budget(BigDecimal.valueOf(120.0))
                .build();
    }
}