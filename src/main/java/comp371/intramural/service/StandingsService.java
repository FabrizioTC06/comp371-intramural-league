package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.TeamStanding;
import comp371.intramural.domain.rules.SportRulesRegistry;
import comp371.intramural.repository.LeagueRepository;
import comp371.intramural.repository.MatchRepository;
import comp371.intramural.repository.TeamRepository;

import java.util.List;

public class StandingsService {
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final SportRulesRegistry rulesRegistry;
    private final StandingsCalculator calculator;

    public StandingsService(LeagueRepository leagueRepository, TeamRepository teamRepository,
                            MatchRepository matchRepository, SportRulesRegistry rulesRegistry,
                            StandingsCalculator calculator) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.rulesRegistry = rulesRegistry;
        this.calculator = calculator;
    }

    public List<TeamStanding> getStandings(String leagueId) {
        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new IllegalArgumentException("League not found: " + leagueId));
        return calculator.calculate(
                teamRepository.findByLeagueId(leagueId),
                matchRepository.findByLeagueId(leagueId),
                rulesRegistry.rulesFor(league.getSport()));
    }
}
