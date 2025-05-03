package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;

import java.util.Set;

public class TeamDataFactory {

    public static EuropeChampionsLeague createLeague(String name, String country) {
        return EuropeChampionsLeague.builder()
                .name(name)
                .country(country)
                .teams(Set.of())
                .build();
    }

    public static Team createTeam(String name, Long managerId, Long budgetId, EuropeChampionsLeague league) {
        return Team.builder()
                .name(name)
                .managerId(managerId)
                .budgetId(budgetId)
                .league(league)
                .build();
    }
}