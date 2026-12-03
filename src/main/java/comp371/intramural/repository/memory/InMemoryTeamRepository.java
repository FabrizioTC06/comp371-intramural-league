package comp371.intramural.repository.memory;

import comp371.intramural.domain.Team;
import comp371.intramural.repository.TeamRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTeamRepository implements TeamRepository {
    private final Map<String, Team> teams = new LinkedHashMap<>();

    @Override
    public void save(Team team) { teams.put(team.getId(), team); }

    @Override
    public Optional<Team> findById(String id) { return Optional.ofNullable(teams.get(id)); }

    @Override
    public List<Team> findByLeagueId(String leagueId) {
        return teams.values().stream().filter(t -> t.getLeagueId().equals(leagueId)).toList();
    }
}
