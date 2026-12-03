package comp371.intramural.domain.rules;

import comp371.intramural.domain.MatchOutcome;
import comp371.intramural.domain.Sport;

public class VolleyballRules implements SportRules {
    @Override public Sport sport() { return Sport.VOLLEYBALL; }
    @Override public int minRosterSize() { return 6; }
    @Override public int maxRosterSize() { return 12; }
    @Override public boolean allowsDraws() { return false; }

    @Override
    public int pointsFor(MatchOutcome outcome) {
        return outcome == MatchOutcome.WIN ? 3 : 0;
    }
}
