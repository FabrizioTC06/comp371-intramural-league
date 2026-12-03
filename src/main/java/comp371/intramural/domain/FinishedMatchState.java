package comp371.intramural.domain;

import comp371.intramural.domain.rules.SportRules;

abstract class FinishedMatchState implements MatchState {

    @Override
    public void recordResult(Match match, int homeScore, int awayScore, SportRules rules) {
        throw rejected("record a result for");
    }

    @Override
    public void forfeit(Match match, String forfeitingTeamId) {
        throw rejected("forfeit");
    }

    @Override
    public void cancel(Match match) {
        throw rejected("cancel");
    }

    private IllegalStateException rejected(String action) {
        return new IllegalStateException("Cannot " + action + " a match that is " + status() + ".");
    }
}
