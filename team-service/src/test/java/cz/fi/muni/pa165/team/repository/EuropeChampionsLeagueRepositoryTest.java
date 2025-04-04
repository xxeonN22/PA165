package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EuropeChampionsLeagueRepositoryTest {

    private EuropeChampionsLeagueRepository leagueRepository;

    @BeforeEach
    void setUp() {
        leagueRepository = new EuropeChampionsLeagueRepository();
    }

    @Test
    void saveAndFindById_shouldReturnSavedLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        leagueRepository.save(league);

        Optional<EuropeChampionsLeague> found = leagueRepository.findById(league.getId());

        assertThat(found).isPresent().contains(league);
    }

    @Test
    void findById_shouldReturnEmptyIfNotExists() {
        Optional<EuropeChampionsLeague> result = leagueRepository.findById(UUID.randomUUID());
        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllLeagues() {
        EuropeChampionsLeague league1 = TestDataFactory.createLeague();
        EuropeChampionsLeague league2 = league1.toBuilder()
                .id(UUID.randomUUID())
                .name("Švajčiarska liga")
                .build();

        leagueRepository.save(league1);
        leagueRepository.save(league2);

        List<EuropeChampionsLeague> result = leagueRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(league1, league2);
    }

    @Test
    void delete_shouldRemoveLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        leagueRepository.save(league);

        leagueRepository.delete(league.getId());

        assertThat(leagueRepository.findById(league.getId())).isEmpty();
    }
}