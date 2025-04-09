package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.*;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TeamWithoutIdDto;
import cz.fi.muni.pa165.team.api.dto.TransferPlayerRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;

import java.util.List;

public class TestDataFactory {

    public static final Long DEFAULT_TEAM_ID = 1L;
    public static final Long DEFAULT_PLAYER_ID = 2L;
    public static final Long DEFAULT_MANAGER_ID = 3L;
    public static final Long DEFAULT_LEAGUE_ID = 4L;
    public static final Long DEFAULT_TRANSACTION_ID = 5L;

    public static Player createPlayer() {
        return Player.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName("Peter")
                .lastName("Puk")
                .marketValue(1_500_000f)
                .position(PlayerPosition.DEFENDER)
                .strength(85)
                .build();
    }

    public static Manager createManager() {
        return Manager.builder()
                .id(DEFAULT_MANAGER_ID)
                .firstName("Jakub")
                .lastName("Tréner")
                .userName("j.trener")
                .email("jakub.trener@hokej.sk")
                .role(UserRole.MANAGER)
                .build();
    }

    public static EuropeChampionsLeague createLeague() {
        return EuropeChampionsLeague.builder()
                .id(DEFAULT_LEAGUE_ID)
                .name("Tipsport Extraliga")
                .country("Slovakia")
                .teams(List.of())
                .build();
    }

    public static Team createTeam() {
        return Team.builder()
                .id(DEFAULT_TEAM_ID)
                .name("HC Košice")
                .budget(2_000_000f)
                .manager(createManager())
                .players(List.of(createPlayer()))
                .league(createLeague())
                .build();
    }

    public static Transaction createTransaction() {
        return Transaction.builder()
                .id(DEFAULT_TRANSACTION_ID)
                .player(createPlayer())
                .fromTeam(createTeam())
                .toTeam(createTeam().toBuilder().id(100L).name("HC Slovan Bratislava").build())
                .amount(500_000f)
                .transferType(TransferType.TRANSFER_OUT)
                .build();
    }

    public static TeamWithoutIdDto createTeamWithoutIdDto() {
        return TeamWithoutIdDto.builder()
                .name("HC Košice")
                .budget(2_000_000f)
                .build();
    }

    public static CreateTeamRequestDto createCreateTeamRequestDto() {
        return CreateTeamRequestDto.builder()
                .team(createTeamWithoutIdDto())
                .leagueId(DEFAULT_LEAGUE_ID)
                .managerId(DEFAULT_MANAGER_ID)
                .playerIds(List.of(DEFAULT_PLAYER_ID))
                .build();
    }

    public static UpdateTeamRequestDto createUpdateTeamRequestDto() {
        return UpdateTeamRequestDto.builder()
                .team(BaseTeamDto.builder()
                        .id(DEFAULT_TEAM_ID)
                        .name("HC Košice Updated")
                        .budget(2_200_000f)
                        .build())
                .leagueId(DEFAULT_LEAGUE_ID)
                .managerId(DEFAULT_MANAGER_ID)
                .playerIds(List.of(DEFAULT_PLAYER_ID))
                .build();
    }

    public static TransferPlayerRequestDto createTransferPlayerRequestDto() {
        return TransferPlayerRequestDto.builder()
                .fromTeamId(DEFAULT_TEAM_ID)
                .toTeamId(100L)
                .playerId(DEFAULT_PLAYER_ID)
                .build();
    }

    public static LeagueWithoutTeamsDto createLeagueWithoutTeamsDto() {
        return LeagueWithoutTeamsDto.builder()
                .id(DEFAULT_LEAGUE_ID)
                .name("Tipsport Extraliga")
                .country("Slovakia")
                .build();
    }

    public static TeamDto createTeamDto() {
        return TeamDto.builder()
                .team(BaseTeamDto.builder()
                        .id(DEFAULT_TEAM_ID)
                        .name("HC Košice")
                        .budget(2_000_000f)
                        .build())
                .league(LeagueWithoutTeamsDto.builder()
                        .id(DEFAULT_LEAGUE_ID)
                        .name("Tipsport Extraliga")
                        .country("Slovakia")
                        .build())
                .manager(ManagerShortDto.builder()
                        .id(DEFAULT_MANAGER_ID)
                        .firstName("Jakub")
                        .lastName("Tréner")
                        .build())
                .players(List.of(PlayerShortDto.builder()
                        .id(DEFAULT_PLAYER_ID)
                        .firstName("Peter")
                        .lastName("Puk")
                        .marketValue(1_500)
                        .position(PlayerPosition.DEFENDER)
                        .strength(85)
                        .build()))
                .build();
    }

    public static TeamWithLeagueAndManagerDto createTeamWithLeagueAndManagerDto() {
        return TeamWithLeagueAndManagerDto.builder()
                .team(BaseTeamDto.builder()
                        .id(DEFAULT_TEAM_ID)
                        .name("HC Košice")
                        .budget(2_000_000f)
                        .build())
                .league(LeagueWithoutTeamsDto.builder()
                        .id(DEFAULT_LEAGUE_ID)
                        .name("Tipsport Extraliga")
                        .country("Slovakia")
                        .build())
                .manager(ManagerShortDto.builder()
                        .id(DEFAULT_MANAGER_ID)
                        .firstName("Jakub")
                        .lastName("Tréner")
                        .build())
                .build();
    }

    public static TeamDetailResponseDto createTeamDetailDto() {
        return TeamDetailResponseDto.builder()
                .id(DEFAULT_TEAM_ID)
                .name("HC Košice")
                .budget(2_000_000f)
                .league(LeagueWithoutTeamsDto.builder()
                        .id(DEFAULT_LEAGUE_ID)
                        .name("Tipsport Extraliga")
                        .country("Slovakia")
                        .build())
                .manager(ManagerShortDto.builder()
                        .id(DEFAULT_MANAGER_ID)
                        .firstName("Jakub")
                        .lastName("Tréner")
                        .build())
                .players(List.of(
                        PlayerShortDto.builder()
                                .id(DEFAULT_PLAYER_ID)
                                .firstName("Peter")
                                .lastName("Puk")
                                .marketValue(1_500)
                                .position(PlayerPosition.DEFENDER)
                                .strength(85)
                                .build()
                ))
                .build();
    }
}
