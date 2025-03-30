package cz.fi.muni.pa165.team.config;

import cz.fi.muni.pa165.team.data.enums.PlayerPosition;
import cz.fi.muni.pa165.team.data.enums.TransferType;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Player;
import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.data.model.Transaction;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.data.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InsertInitialDataService {

    private final TeamRepository teamRepository;
    private final EuropeChampionsLeagueRepository leagueRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public InsertInitialDataService(TeamRepository teamRepository,
                                    EuropeChampionsLeagueRepository leagueRepository,
                                    TransactionRepository transactionRepository) {
        this.teamRepository = teamRepository;
        this.leagueRepository = leagueRepository;
        this.transactionRepository = transactionRepository;
    }

    @PostConstruct
    public void insertInitialData() {
        insertLeagues();
        insertTeams();
        insertTransactions();
    }

    private void insertLeagues() {
        List<EuropeChampionsLeague> leagues = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            EuropeChampionsLeague league = new EuropeChampionsLeague();
            league.setId(UUID.randomUUID());
            league.setName("League " + i);
            league.setCountry("Country " + i);
            leagues.add(league);
        }

        leagues.forEach(leagueRepository::save);
    }

    private void insertTeams() {
        List<EuropeChampionsLeague> leagues = leagueRepository.findAll();
        List<Team> teams = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            Team team = new Team();
            team.setId(UUID.randomUUID());
            team.setName("Team " + i);
            team.setBudget(500_000f + i * 100_000f);
            EuropeChampionsLeague league = leagues.get((i - 1) % leagues.size());
            team.setLeague(league);

            List<Player> players = new ArrayList<>();
            for (int j = 1; j <= 3; j++) {
                Player player = new Player();
                player.setId(UUID.randomUUID());
                player.setFirstName("Player" + i + "_" + j);
                player.setLastName("Lastname");
                player.setMarketValue(100_000f + j * 50_000f);
                player.setPosition(PlayerPosition.values()[j % PlayerPosition.values().length]);
                player.setStrength(50 + j * 5);
                player.setTeam(team);
                players.add(player);
            }

            team.setPlayers(players);
            teams.add(team);
        }

        teams.forEach(teamRepository::save);
    }

    private void insertTransactions() {
        List<Team> teams = teamRepository.findAll();
        List<Transaction> transactions = new ArrayList<>();

        for (int i = 0; i < Math.min(teams.size(), 3); i++) {
            Player player = teams.get(i).getPlayers().get(0);

            Transaction transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setPlayer(player);
            transaction.setFromTeam(teams.get(i));
            transaction.setToTeam(i + 1 < teams.size() ? teams.get(i + 1) : null);
            transaction.setAmount(100_000f + i * 10_000f);
            transaction.setTransferType(i % 2 == 0 ? TransferType.TRANSFER_IN : TransferType.TRANSFER_OUT);

            transactions.add(transaction);
        }

        transactions.forEach(transactionRepository::save);
    }
}

