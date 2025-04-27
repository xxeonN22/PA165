package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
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

    @Test
    void saveAndFindById_shouldReturnSavedLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueWithName("Save League");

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
        EuropeChampionsLeague league1 = TestDataFactory.createLeagueWithName("League 1");
        EuropeChampionsLeague league2 = TestDataFactory.createLeagueWithName("League 2");

        leagueRepository.saveAll(List.of(league1, league2));

        List<EuropeChampionsLeague> result = leagueRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(league1, league2);
    }

    @Test
    void delete_shouldRemoveLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueWithName("Delete League");
        leagueRepository.save(league);

        leagueRepository.deleteById(league.getId());

        assertThat(leagueRepository.findById(league.getId())).isEmpty();
    }

    @Test
    void findAllActive_shouldReturnOnlyActiveLeagues() {
        EuropeChampionsLeague activeLeague = TestDataFactory.createLeagueWithName("Active League");
        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeagueWithName("Deleted League").toBuilder()
                .deletedAt(java.time.Instant.now())
                .build();

        leagueRepository.saveAll(List.of(activeLeague, deletedLeague));

        List<EuropeChampionsLeague> result = leagueRepository.findAllActive();

        assertThat(result).containsExactly(activeLeague);
        assertThat(result).doesNotContain(deletedLeague);
    }

    @Test
    void findActiveById_shouldReturnActiveLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueWithName("Find Active League");
        leagueRepository.save(league);

        Optional<EuropeChampionsLeague> found = leagueRepository.findActiveById(league.getId());

        assertThat(found).isPresent().contains(league);
    }

    @Test
    void findActiveById_shouldReturnEmptyIfLeagueIsDeleted() {
        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeagueWithName("Deleted League").toBuilder()
                .deletedAt(java.time.Instant.now())
                .build();
        leagueRepository.save(deletedLeague);

        Optional<EuropeChampionsLeague> found = leagueRepository.findActiveById(deletedLeague.getId());

        assertThat(found).isEmpty();
    }

    @Test
    void existsByNameAndActive_shouldReturnTrueForExistingActiveLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueWithName("Active League Check");
        leagueRepository.save(league);

        boolean exists = leagueRepository.existsByNameAndActive(league.getName());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByNameAndActive_shouldReturnFalseForDeletedLeague() {
        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeagueWithName("Deleted League Check").toBuilder()
                .deletedAt(java.time.Instant.now())
                .build();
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
        EuropeChampionsLeague league = TestDataFactory.createLeagueWithName("Exclude League");
        leagueRepository.save(league);

        boolean exists = leagueRepository.existsByNameAndActiveExcludingId(league.getName(), league.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameAndActiveExcludingId_shouldReturnTrueIfOtherLeagueWithSameNameExists() {
        EuropeChampionsLeague firstLeague = TestDataFactory.createLeagueWithName("SameName League");
        EuropeChampionsLeague secondLeague = TestDataFactory.createLeagueWithName("SameName League 2");

        leagueRepository.saveAll(List.of(firstLeague, secondLeague));

        boolean exists = leagueRepository.existsByNameAndActiveExcludingId(firstLeague.getName(), 9999L);

        assertThat(exists).isTrue();
    }
}