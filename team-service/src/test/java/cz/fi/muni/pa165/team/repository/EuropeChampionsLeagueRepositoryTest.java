package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EuropeChampionsLeagueRepositoryTest {

    private EuropeChampionsLeagueRepository repository;
    private final UUID leagueId = TestDataFactory.LEAGUE_ID;
    private final String leagueName = "European League";

    @BeforeEach
    void setUp() {
        repository = new EuropeChampionsLeagueRepository();

        EuropeChampionsLeague league = TestDataFactory.createLeagueEntity();
        repository.save(league);
    }

    @Test
    void findById_existingLeague_returnsLeague() {
        Optional<EuropeChampionsLeague> found = repository.findById(leagueId);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(leagueName);
    }

    @Test
    void findById_notExisting_returnsEmpty() {
        Optional<EuropeChampionsLeague> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findByName_existingName_returnsLeague() {
        Optional<EuropeChampionsLeague> found = repository.findByName(leagueName);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(leagueId);
    }

    @Test
    void findByName_notExisting_returnsEmpty() {
        Optional<EuropeChampionsLeague> found = repository.findByName("Nonexistent League");

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneLeague() {
        List<EuropeChampionsLeague> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void save_newLeague_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        EuropeChampionsLeague newLeague = TestDataFactory.createLeagueEntity();
        newLeague.setId(newId);
        newLeague.setName("New League");

        repository.save(newLeague);

        Optional<EuropeChampionsLeague> found = repository.findById(newId);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("New League");
    }

    @Test
    void delete_existingLeague_removedSuccessfully() {
        repository.delete(leagueId);

        Optional<EuropeChampionsLeague> found = repository.findById(leagueId);
        assertThat(found).isEmpty();
    }
}