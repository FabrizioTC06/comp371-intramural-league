package comp371.intramural.repository;

import comp371.intramural.domain.Team;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {
    void save(Team team);

    Optional<Team> findById(String id);

    List<Team> findByLeagueId(String leagueId);
}
