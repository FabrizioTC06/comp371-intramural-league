package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Match;
import comp371.intramural.domain.MatchStatus;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.rules.SportRulesRegistry;
import comp371.intramural.repository.LeagueRepository;
import comp371.intramural.repository.MatchRepository;
import comp371.intramural.repository.TeamRepository;

import java.time.LocalDate;
import java.util.List;

public class MatchService {
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final SportRulesRegistry rulesRegistry;

    public MatchService(LeagueRepository leagueRepository, TeamRepository teamRepository,
                        MatchRepository matchRepository, SportRulesRegistry rulesRegistry) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.rulesRegistry = rulesRegistry;
    }

    public Match scheduleMatch(String leagueId, String homeTeamId, String awayTeamId, LocalDate date) {
        findLeague(leagueId);
        if (date == null) {
            throw new IllegalArgumentException("Match date is required.");
        }
        if (homeTeamId.equals(awayTeamId)) {
            throw new IllegalArgumentException("A team cannot play against itself.");
        }
        Team home = findTeamInLeague(homeTeamId, leagueId);
        Team away = findTeamInLeague(awayTeamId, leagueId);

        for (Match existing : matchRepository.findByLeagueId(leagueId)) {
            if (existing.getDate().equals(date) && existing.getStatus() != MatchStatus.CANCELLED) {
                if (existing.involves(home.getId())) {
                    throw new IllegalArgumentException(home.getName() + " already has a match on " + date + ".");
                }
                if (existing.involves(away.getId())) {
                    throw new IllegalArgumentException(away.getName() + " already has a match on " + date + ".");
                }
            }
        }

        Match match = new Match(IdGenerator.newId(), leagueId, home.getId(), away.getId(), date);
        matchRepository.save(match);
        return match;
    }

    public Match recordResult(String matchId, int homeScore, int awayScore) {
        Match match = findMatch(matchId);
        League league = findLeague(match.getLeagueId());
        match.recordResult(homeScore, awayScore, rulesRegistry.rulesFor(league.getSport()));
        matchRepository.update(match);
        return match;
    }

    public Match forfeitMatch(String matchId, String forfeitingTeamId) {
        Match match = findMatch(matchId);
        match.forfeit(forfeitingTeamId);
        matchRepository.update(match);
        return match;
    }

    public Match cancelMatch(String matchId) {
        Match match = findMatch(matchId);
        match.cancel();
        matchRepository.update(match);
        return match;
    }

    public List<Match> listMatches(String leagueId) {
        return matchRepository.findByLeagueId(leagueId);
    }

    private Match findMatch(String matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));
    }

    private League findLeague(String leagueId) {
        return leagueRepository.findById(leagueId)
                .orElseThrow(() -> new IllegalArgumentException("League not found: " + leagueId));
    }

    private Team findTeamInLeague(String teamId, String leagueId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Team not found: " + teamId));
        if (!team.getLeagueId().equals(leagueId)) {
            throw new IllegalArgumentException("Team '" + team.getName() + "' does not belong to this league.");
        }
        return team;
    }
}
