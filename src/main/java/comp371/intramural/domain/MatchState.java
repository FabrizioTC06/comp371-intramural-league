package comp371.intramural.domain;

import comp371.intramural.domain.rules.SportRules;

public interface MatchState {
    MatchStatus status();

    void recordResult(Match match, int homeScore, int awayScore, SportRules rules);

    void forfeit(Match match, String forfeitingTeamId);

    void cancel(Match match);

    static MatchState of(MatchStatus status) {
        return switch (status) {
            case SCHEDULED -> ScheduledState.INSTANCE;
            case COMPLETED -> CompletedState.INSTANCE;
            case FORFEITED -> ForfeitedState.INSTANCE;
            case CANCELLED -> CancelledState.INSTANCE;
        };
    }
}
