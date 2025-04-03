package cz.fi.muni.pa165.game.utils.schedule;

import cz.fi.muni.pa165.game.data.model.Match;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ScheduleGenerationStrategy {

    List<Match> generateSchedule(Set<UUID> teamIds, int year, UUID leagueId);
}
