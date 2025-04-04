package cz.fi.muni.pa165.game.config;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;
import cz.fi.muni.pa165.game.data.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InsertInitialDataService implements ApplicationListener<ApplicationReadyEvent> {
    private final GameRepository gameRepository;


    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        insertGames();
    }

    private void insertGames() {
        UUID leagueId1 = UUID.randomUUID();
        UUID leagueId2 = UUID.randomUUID();
        int season2025 = 2025;

        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();
        UUID teamC = UUID.randomUUID();
        UUID teamD = UUID.randomUUID();

        List<Game> games = List.of(
                Game.builder()
                        .id(UUID.randomUUID())
                        .leagueId(leagueId1)
                        .seasonYear(season2025)
                        .firstTeamId(teamA)
                        .secondTeamId(teamB)
                        .date(LocalDateTime.now().plusDays(1))
                        .result(Result.builder()
                                .firstTeamScore(2)
                                .secondTeamScore(1)
                                .result(GameResult.TEAM_ONE_WINS)
                                .build())
                        .build(),

                Game.builder()
                        .id(UUID.randomUUID())
                        .leagueId(leagueId1)
                        .seasonYear(season2025)
                        .firstTeamId(teamC)
                        .secondTeamId(teamD)
                        .date(LocalDateTime.now().plusDays(2))
                        .result(Result.builder()
                                .firstTeamScore(3)
                                .secondTeamScore(3)
                                .result(GameResult.DRAW)
                                .build())
                        .build(),

                Game.builder()
                        .id(UUID.randomUUID())
                        .leagueId(leagueId2)
                        .seasonYear(season2025)
                        .firstTeamId(teamA)
                        .secondTeamId(teamC)
                        .date(LocalDateTime.now().plusDays(3))
                        .result(null)
                        .build()
        );

        games.forEach(gameRepository::save);
    }
}
