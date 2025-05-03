package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements ApplicationRunner {

    private final EuropeChampionsLeagueRepository leagueRepository;
    private final TeamRepository teamRepository;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder] Clearing leagues and teams as requested...");
            teamRepository.deleteAll();
            leagueRepository.deleteAll();
        }

        if (!seedEnabled) return;

        if (leagueRepository.count() > 0 || teamRepository.count() > 0) {
            log.info("[DatabaseSeeder] Data already exists, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder] Seeding leagues and teams...");

        EuropeChampionsLeague czechLeague = TeamDataFactory.createLeague("Tipsport Extraliga", "Česká republika");
        EuropeChampionsLeague slovakLeague = TeamDataFactory.createLeague("TIPOS Extraliga", "Slovensko");

        Team team1 = TeamDataFactory.createTeam("HC Kometa Brno", 2L, 1L, czechLeague);
        Team team2 = TeamDataFactory.createTeam("HC Oceláři Třinec", 3L, 2L, czechLeague);

        Team team3 = TeamDataFactory.createTeam("HC Košice", 3L, 3L, slovakLeague);
        Team team4 = TeamDataFactory.createTeam("HC Slovan Bratislava", 4L, 4L, slovakLeague);

        czechLeague.setTeams(Set.of(team1, team2));
        slovakLeague.setTeams(Set.of(team3, team4));

        leagueRepository.save(czechLeague);
        leagueRepository.save(slovakLeague);

        log.info("[DatabaseSeeder] Seeding complete.");
    }
}