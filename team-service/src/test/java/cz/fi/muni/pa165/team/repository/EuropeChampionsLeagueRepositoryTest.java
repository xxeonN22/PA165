package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EuropeChampionsLeagueRepositoryTest {

    @Autowired
    private EuropeChampionsLeagueRepository leagueRepository;

    private EuropeChampionsLeague league;

    @BeforeEach
    void setUp() {
        this.league = TestDataFactory.createLeague();
    }

    @Test
    void saveAndFindById_shouldReturnSavedLeague() {
        leagueRepository.save(league);

        Optional<EuropeChampionsLeague> found = leagueRepository.findById(league.getId());

        assertThat(found).isPresent().contains(league);
    }

    @Test
    void findById_shouldReturnEmptyIfNotExists() {
        Long nonExistentId = 1000L;
        Optional<EuropeChampionsLeague> result = leagueRepository.findById(nonExistentId);
        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllLeagues() {
        EuropeChampionsLeague league1 = TestDataFactory.createLeague();
        EuropeChampionsLeague league2 = league1.toBuilder().name("Švajčiarska liga").build();

        leagueRepository.save(league1);
        leagueRepository.save(league2);

        List<EuropeChampionsLeague> result = leagueRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(league1, league2);
    }

    @Test
    void delete_shouldRemoveLeague() {
        leagueRepository.save(league);

        leagueRepository.deleteById(league.getId());

        assertThat(leagueRepository.findById(league.getId())).isEmpty();
    }
}