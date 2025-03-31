package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.ManagerDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TestDataFactory {

    public static final UUID TEAM_ID_1 = UUID.fromString("223e4567-e89b-12d3-a456-426614174001");
    public static final UUID TEAM_ID_2 = UUID.fromString("323e4567-e89b-12d3-a456-426614174002");
    public static final UUID MANAGER_ID = UUID.fromString("423e4567-e89b-12d3-a456-426614174003");
    public static final UUID PLAYER_ID = UUID.fromString("523e4567-e89b-12d3-a456-426614174004");
    public static final UUID LEAGUE_ID = UUID.fromString("623e4567-e89b-12d3-a456-426614174005");
    public static final UUID TRANSACTION_ID = UUID.fromString("723e4567-e89b-12d3-a456-426614174006");

    public static Team createTeamEntityOne() {
        Team team = new Team();
        team.setId(TEAM_ID_1);
        team.setName("Team One");
        team.setBudget(1_000_000f);
        team.setManager(createManagerEntity());
        team.setLeague(createLeagueEntity());
        team.setPlayers(new ArrayList<>(List.of(createPlayerEntity())));
        return team;
    }

    public static Team createTeamEntityTwo() {
        Team team = new Team();
        team.setId(TEAM_ID_2);
        team.setName("Team Two");
        team.setBudget(1_200_000f);
        team.setManager(null);
        team.setLeague(createLeagueEntity());
        team.setPlayers(new ArrayList<>());
        return team;
    }

    public static Manager createManagerEntity() {
        Manager manager = new Manager();
        manager.setId(MANAGER_ID);
        manager.setFirstName("John");
        manager.setLastName("Doe");
        manager.setUserName("johndoe");
        manager.setEmail("john.doe@example.com");
        manager.setRole(UserRole.MANAGER);
        manager.setTeam(null);
        return manager;
    }

    public static Player createPlayerEntity() {
        Player player = new Player();
        player.setId(PLAYER_ID);
        player.setFirstName("Miro");
        player.setLastName("Satan");
        player.setMarketValue(500_000f);
        player.setStrength(90);
        player.setPosition(PlayerPosition.FORWARD);
        player.setTeam(null);
        return player;
    }

    public static EuropeChampionsLeague createLeagueEntity() {
        EuropeChampionsLeague league = new EuropeChampionsLeague();
        league.setId(LEAGUE_ID);
        league.setName("European League");
        league.setCountry("Somewhere");
        league.setTeams(List.of());
        return league;
    }

    public static Transaction createTransactionEntity() {
        Transaction transaction = new Transaction();
        transaction.setId(TRANSACTION_ID);
        transaction.setPlayer(createPlayerEntity());
        transaction.setFromTeam(createTeamEntityOne());
        transaction.setToTeam(createTeamEntityTwo());
        transaction.setAmount(500_000f);
        transaction.setTransferType(TransferType.TRANSFER_OUT);
        return transaction;
    }

    public static TeamDto createTeamDtoOne() {
        TeamDto dto = new TeamDto();
        dto.setId(TEAM_ID_1);
        dto.setName("Team One");
        dto.setBudget(1_000_000f);
        dto.setManager(createManagerDto());
        dto.setLeague(createLeagueDto());
        dto.setPlayers(List.of(createPlayerResponseDto()));
        return dto;
    }

    public static TeamSimpleResponseDto createTeamSimpleDtoOne() {
        TeamSimpleResponseDto dto = new TeamSimpleResponseDto();
        dto.setId(TEAM_ID_1);
        dto.setName("Team One");
        dto.setBudget(1_000_000f);
        return dto;
    }

    public static ManagerDto createManagerDto() {
        ManagerDto dto = new ManagerDto();
        dto.setId(MANAGER_ID);
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setUserName("johndoe");
        dto.setEmail("john.doe@example.com");
        dto.setRole(UserRole.MANAGER);
        dto.setTeam(null);
        return dto;
    }

    public static PlayerResponseDto createPlayerResponseDto() {
        PlayerResponseDto dto = new PlayerResponseDto();
        dto.setId(PLAYER_ID);
        dto.setFirstName("Miro");
        dto.setLastName("Satan");
        dto.setTeam(null);
        dto.setMarketValue(500_000f);
        dto.setPosition(PlayerPosition.FORWARD);
        dto.setStrength(90);
        return dto;
    }

    public static EuropeChampionsLeagueDto createLeagueDto() {
        EuropeChampionsLeagueDto dto = new EuropeChampionsLeagueDto();
        dto.setId(LEAGUE_ID);
        dto.setName("European League");
        dto.setCountry("Somewhere");
        dto.setTeams(List.of(createTeamSimpleDtoOne()));
        return dto;
    }
}