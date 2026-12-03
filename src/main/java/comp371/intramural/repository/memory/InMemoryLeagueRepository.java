package comp371.intramural.repository.memory;

import comp371.intramural.domain.League;
import comp371.intramural.repository.LeagueRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryLeagueRepository implements LeagueRepository {
    private final Map<String, League> leagues = new LinkedHashMap<>();

    @Override
    public void save(League league) { leagues.put(league.getId(), league); }

    @Override
    public Optional<League> findById(String id) { return Optional.ofNullable(leagues.get(id)); }

    @Override
    public List<League> findAll() { return new ArrayList<>(leagues.values()); }
}
