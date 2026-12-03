package comp371.intramural.repository;

import comp371.intramural.domain.Match;

import java.util.List;
import java.util.Optional;

public interface MatchRepository {
    void save(Match match);

    Optional<Match> findById(String id);

    List<Match> findByLeagueId(String leagueId);

    void update(Match match);
}
