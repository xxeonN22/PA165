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

import java.util.UUID;

public class TestDataFactory {

    public static final UUID DEFAULT_PLAYER_ID = UUID.fromString("d290f1ee-6c54-4b01-90e6-d701748f0851");
    public static final UUID DEFAULT_TEAM_ID = UUID.fromString("a510c1c2-3a42-4ed4-94c4-93c9d3a45c3f");
    public static final UUID DEFAULT_MANAGER_ID = UUID.fromString("e112ce8e-0c5e-4f01-851a-3387ea7f8f60");
    public static final UUID DEFAULT_LEAGUE_ID = UUID.fromString("b110d7e2-5db7-4c0b-b3e2-c8327b4ffcad");

    public static Player createPlayerEntity() {
        return Player.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(9.5f)
                .position(PlayerPosition.FORWARD)
                .strength(92)
                .team(createTeamEntityWithoutPlayers())
                .build();
    }

    public static Player createPlayerEntityWithId(UUID id) {
        return createPlayerEntity().toBuilder().id(id).build();
    }

    public static UpsertPlayerRequestDto createPlayerRequestDto() {
        return UpsertPlayerRequestDto.builder()
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(9.5f)
                .position(PlayerPositionDto.FORWARD)
                .strength(92)
                .build();
    }

    public static PlayerResponseDto createPlayerResponseDto() {
        return PlayerResponseDto.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName("Connor")
                .lastName("McDavid")
                .marketValue(9.5f)
                .position(PlayerPosition.FORWARD)
                .strength(92)
                .team(createTeamSimpleResponseDto())
                .build();
    }

    public static Team createTeamEntityWithoutPlayers() {
        return Team.builder()
                .id(DEFAULT_TEAM_ID)
                .name("Edmonton Oilers")
                .budget(120.0f)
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
                .budget(120.0f)
                .build();
    }
}