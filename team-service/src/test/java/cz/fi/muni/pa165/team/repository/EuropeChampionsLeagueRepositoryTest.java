package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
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

    @Test
    void findAllActive_shouldReturnOnlyActiveLeagues() {
        EuropeChampionsLeague activeLeague = TestDataFactory.createLeague();
        EuropeChampionsLeague deletedLeague = activeLeague.toBuilder().name("Deleted League").deletedAt(java.time.Instant.now()).build();

        leagueRepository.save(activeLeague);
        leagueRepository.save(deletedLeague);

        List<EuropeChampionsLeague> result = leagueRepository.findAllActive();

        assertThat(result).containsExactly(activeLeague);
        assertThat(result).doesNotContain(deletedLeague);
    }

    @Test
    void findActiveById_shouldReturnActiveLeague() {
        leagueRepository.save(league);

        Optional<EuropeChampionsLeague> found = leagueRepository.findActiveById(league.getId());

        assertThat(found).isPresent().contains(league);
    }

    @Test
    void findActiveById_shouldReturnEmptyIfLeagueIsDeleted() {
        EuropeChampionsLeague deletedLeague = league.toBuilder().deletedAt(java.time.Instant.now()).build();
        leagueRepository.save(deletedLeague);

        Optional<EuropeChampionsLeague> found = leagueRepository.findActiveById(deletedLeague.getId());

        assertThat(found).isEmpty();
    }

    @Test
    void existsByNameAndActive_shouldReturnTrueForExistingActiveLeague() {
        leagueRepository.save(league);

        boolean exists = leagueRepository.existsByNameAndActive(league.getName());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByNameAndActive_shouldReturnFalseForDeletedLeague() {
        EuropeChampionsLeague deletedLeague = league.toBuilder().deletedAt(java.time.Instant.now()).build();
        leagueRepository.save(deletedLeague);

        boolean exists = leagueRepository.existsByNameAndActive(deletedLeague.getName());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameAndActive_shouldReturnFalseForNonExistingLeague() {
        boolean exists = leagueRepository.existsByNameAndActive("Nonexistent League");

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameAndActiveExcludingId_shouldReturnFalseWhenExcluded() {
        leagueRepository.save(league);

        boolean exists = leagueRepository.existsByNameAndActiveExcludingId(league.getName(), league.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameAndActiveExcludingId_shouldReturnTrueIfOtherLeagueWithSameNameExists() {
        leagueRepository.save(league);

        EuropeChampionsLeague anotherLeague = TestDataFactory.createLeague().toBuilder().name(league.getName()).build();
        leagueRepository.save(anotherLeague);

        boolean exists = leagueRepository.existsByNameAndActiveExcludingId(league.getName(), 999L);

        assertThat(exists).isTrue();
    }
}