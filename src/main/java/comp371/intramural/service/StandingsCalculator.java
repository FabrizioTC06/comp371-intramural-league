package comp371.intramural.service;

import comp371.intramural.domain.Match;
import comp371.intramural.domain.MatchOutcome;
import comp371.intramural.domain.MatchStatus;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.TeamStanding;
import comp371.intramural.domain.rules.SportRules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StandingsCalculator {

    public List<TeamStanding> calculate(List<Team> teams, List<Match> matches, SportRules rules) {
        Map<String, TeamStanding> standings = new LinkedHashMap<>();
        for (Team team : teams) {
            standings.put(team.getId(), new TeamStanding(team.getId(), team.getName()));
        }

        for (Match match : matches) {
            if (!match.countsTowardStandings()) {
                continue;
            }
            boolean playedOut = match.getStatus() == MatchStatus.COMPLETED;
            int home = playedOut ? match.getHomeScore() : 0;
            int away = playedOut ? match.getAwayScore() : 0;
            addOutcome(standings, rules, match, match.getHomeTeamId(), home, away);
            addOutcome(standings, rules, match, match.getAwayTeamId(), away, home);
        }

        List<TeamStanding> table = new ArrayList<>(standings.values());
        table.sort(Comparator.comparingInt(TeamStanding::getPoints).reversed()
                .thenComparing(Comparator.comparingInt(TeamStanding::getScoreDifference).reversed())
                .thenComparing(TeamStanding::getTeamName));
        return table;
    }

    private void addOutcome(Map<String, TeamStanding> standings, SportRules rules, Match match,
                            String teamId, int scored, int conceded) {
        TeamStanding standing = standings.get(teamId);
        if (standing == null) {
            return;
        }
        MatchOutcome outcome = match.outcomeFor(teamId).orElseThrow();
        standing.addResult(outcome, rules.pointsFor(outcome), scored, conceded);
    }
}
