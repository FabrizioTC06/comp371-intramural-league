package comp371.intramural.domain;

import comp371.intramural.domain.rules.SoccerRules;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchStateTest {

    @Test
    void finishedMatchesRejectEveryTransition() {
        Match match = new Match("m1", "l1", "home", "away", LocalDate.of(2026, 12, 5));
        match.forfeit("home");

        assertEquals(MatchStatus.FORFEITED, match.getStatus());
        assertEquals("away", match.getWinnerTeamId());
        assertThrows(IllegalStateException.class, () -> match.recordResult(1, 0, new SoccerRules()));
        assertThrows(IllegalStateException.class, match::cancel);
        assertThrows(IllegalStateException.class, () -> match.forfeit("away"));
    }

    @Test
    void statusIsRestoredFromPersistedValue() {
        Match restored = new Match("m2", "l1", "home", "away", LocalDate.of(2026, 12, 5),
                MatchStatus.COMPLETED, 2, 2, null);

        assertEquals(MatchStatus.COMPLETED, restored.getStatus());
        assertThrows(IllegalStateException.class, () -> restored.recordResult(3, 0, new SoccerRules()));
    }
}
