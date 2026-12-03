package comp371.intramural.domain.rules;

import comp371.intramural.domain.MatchOutcome;
import comp371.intramural.domain.Sport;

public class SoccerRules implements SportRules {
    @Override public Sport sport() { return Sport.SOCCER; }
    @Override public int minRosterSize() { return 7; }
    @Override public int maxRosterSize() { return 15; }
    @Override public boolean allowsDraws() { return true; }

    @Override
    public int pointsFor(MatchOutcome outcome) {
        return switch (outcome) {
            case WIN -> 3;
            case DRAW -> 1;
            case LOSS -> 0;
        };
    }
}
