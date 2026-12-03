package comp371.intramural.repository;

import comp371.intramural.domain.League;

import java.util.List;
import java.util.Optional;

public interface LeagueRepository {
    void save(League league);

    Optional<League> findById(String id);

    List<League> findAll();
}
