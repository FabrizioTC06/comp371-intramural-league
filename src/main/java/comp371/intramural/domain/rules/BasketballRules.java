package comp371.intramural.domain.rules;

import comp371.intramural.domain.MatchOutcome;
import comp371.intramural.domain.Sport;

public class BasketballRules implements SportRules {
    @Override public Sport sport() { return Sport.BASKETBALL; }
    @Override public int minRosterSize() { return 5; }
    @Override public int maxRosterSize() { return 10; }
    @Override public boolean allowsDraws() { return false; }

    @Override
    public int pointsFor(MatchOutcome outcome) {
        return outcome == MatchOutcome.WIN ? 2 : 0;
    }
}
