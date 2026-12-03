package comp371.intramural.domain;

import comp371.intramural.domain.rules.SportRules;

import java.time.LocalDate;
import java.util.Optional;

public class Match {
    private final String id;
    private final String leagueId;
    private final String homeTeamId;
    private final String awayTeamId;
    private final LocalDate date;
    private MatchState state;
    private Integer homeScore;
    private Integer awayScore;
    private String winnerTeamId;

    public Match(String id, String leagueId, String homeTeamId, String awayTeamId, LocalDate date) {
        this(id, leagueId, homeTeamId, awayTeamId, date, MatchStatus.SCHEDULED, null, null, null);
    }

    public Match(String id, String leagueId, String homeTeamId, String awayTeamId, LocalDate date,
                 MatchStatus status, Integer homeScore, Integer awayScore, String winnerTeamId) {
        this.id = id;
        this.leagueId = leagueId;
        this.homeTeamId = homeTeamId;
        this.awayTeamId = awayTeamId;
        this.date = date;
        this.state = MatchState.of(status);
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.winnerTeamId = winnerTeamId;
    }

    public void recordResult(int homeScore, int awayScore, SportRules rules) {
        state.recordResult(this, homeScore, awayScore, rules);
    }

    public void forfeit(String forfeitingTeamId) {
        state.forfeit(this, forfeitingTeamId);
    }

    public void cancel() {
        state.cancel(this);
    }

    public boolean involves(String teamId) {
        return homeTeamId.equals(teamId) || awayTeamId.equals(teamId);
    }

    public boolean countsTowardStandings() {
        MatchStatus status = getStatus();
        return status == MatchStatus.COMPLETED || status == MatchStatus.FORFEITED;
    }

    public Optional<MatchOutcome> outcomeFor(String teamId) {
        if (!involves(teamId) || !countsTowardStandings()) {
            return Optional.empty();
        }
        if (winnerTeamId == null) {
            return Optional.of(MatchOutcome.DRAW);
        }
        return Optional.of(winnerTeamId.equals(teamId) ? MatchOutcome.WIN : MatchOutcome.LOSS);
    }

    void applyResult(int homeScore, int awayScore) {
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        if (homeScore > awayScore) {
            this.winnerTeamId = homeTeamId;
        } else if (awayScore > homeScore) {
            this.winnerTeamId = awayTeamId;
        } else {
            this.winnerTeamId = null;
        }
    }

    void applyForfeit(String winnerTeamId) {
        this.winnerTeamId = winnerTeamId;
    }

    void changeState(MatchState newState) {
        this.state = newState;
    }

    public String getId() { return id; }
    public String getLeagueId() { return leagueId; }
    public String getHomeTeamId() { return homeTeamId; }
    public String getAwayTeamId() { return awayTeamId; }
    public LocalDate getDate() { return date; }
    public MatchStatus getStatus() { return state.status(); }
    public Integer getHomeScore() { return homeScore; }
    public Integer getAwayScore() { return awayScore; }
    public String getWinnerTeamId() { return winnerTeamId; }
}
