package comp371.intramural.repository.memory;

import comp371.intramural.domain.Match;
import comp371.intramural.repository.MatchRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryMatchRepository implements MatchRepository {
    private final Map<String, Match> matches = new LinkedHashMap<>();

    @Override
    public void save(Match match) { matches.put(match.getId(), match); }

    @Override
    public Optional<Match> findById(String id) { return Optional.ofNullable(matches.get(id)); }

    @Override
    public List<Match> findByLeagueId(String leagueId) {
        return matches.values().stream().filter(m -> m.getLeagueId().equals(leagueId)).toList();
    }

    @Override
    public void update(Match match) {
        if (!matches.containsKey(match.getId())) {
            throw new IllegalArgumentException("Match not found: " + match.getId());
        }
        matches.put(match.getId(), match);
    }
}
