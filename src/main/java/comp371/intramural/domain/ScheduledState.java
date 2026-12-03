package comp371.intramural.domain;

import comp371.intramural.domain.rules.SportRules;

final class ScheduledState implements MatchState {
    static final ScheduledState INSTANCE = new ScheduledState();

    private ScheduledState() { }

    @Override
    public MatchStatus status() { return MatchStatus.SCHEDULED; }

    @Override
    public void recordResult(Match match, int homeScore, int awayScore, SportRules rules) {
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Scores cannot be negative.");
        }
        if (homeScore == awayScore && !rules.allowsDraws()) {
            throw new IllegalArgumentException("Draws are not allowed in " + rules.sport() + ".");
        }
        match.applyResult(homeScore, awayScore);
        match.changeState(CompletedState.INSTANCE);
    }

    @Override
    public void forfeit(Match match, String forfeitingTeamId) {
        if (!match.involves(forfeitingTeamId)) {
            throw new IllegalArgumentException("The forfeiting team is not part of this match.");
        }
        String winnerId = forfeitingTeamId.equals(match.getHomeTeamId())
                ? match.getAwayTeamId()
                : match.getHomeTeamId();
        match.applyForfeit(winnerId);
        match.changeState(ForfeitedState.INSTANCE);
    }

    @Override
    public void cancel(Match match) {
        match.changeState(CancelledState.INSTANCE);
    }
}
