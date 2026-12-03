package comp371.intramural.domain.rules;

import comp371.intramural.domain.MatchOutcome;
import comp371.intramural.domain.Sport;

public interface SportRules {
    Sport sport();

    int minRosterSize();

    int maxRosterSize();

    boolean allowsDraws();

    int pointsFor(MatchOutcome outcome);
}
