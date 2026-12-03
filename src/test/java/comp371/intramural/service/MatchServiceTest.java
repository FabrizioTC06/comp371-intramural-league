package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Match;
import comp371.intramural.domain.MatchStatus;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchServiceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    @Test
    void scheduleMatchRejectsTeamThatAlreadyPlaysOnSameDate() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Team c = f.team(soccer, "C", 1200, 7);
        f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY);

        assertThrows(IllegalArgumentException.class,
                () -> f.matchService.scheduleMatch(soccer.getId(), a.getId(), c.getId(), DAY));
        f.matchService.scheduleMatch(soccer.getId(), a.getId(), c.getId(), DAY.plusDays(1));
        assertEquals(2, f.matchService.listMatches(soccer.getId()).size());
    }

    @Test
    void recordResultCompletesScheduledMatch() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Match match = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY);

        Match completed = f.matchService.recordResult(match.getId(), 2, 1);

        assertEquals(MatchStatus.COMPLETED, completed.getStatus());
        assertEquals(a.getId(), completed.getWinnerTeamId());
    }

    @Test
    void recordResultRejectsMatchThatIsNoLongerScheduled() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Match first = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY);
        Match second = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY.plusDays(7));
        f.matchService.recordResult(first.getId(), 2, 1);
        f.matchService.cancelMatch(second.getId());

        assertThrows(IllegalStateException.class,
                () -> f.matchService.recordResult(first.getId(), 0, 3));
        assertThrows(IllegalStateException.class,
                () -> f.matchService.recordResult(second.getId(), 1, 0));
        int savedHomeScore = f.matches.findById(first.getId()).orElseThrow().getHomeScore();
        assertEquals(2, savedHomeScore);
    }

    @Test
    void drawIsRejectedForBasketballButAcceptedForSoccer() {
        TestFixture f = new TestFixture();
        League basketball = f.league(Sport.BASKETBALL);
        Team kings = f.team(basketball, "Kings", 2000, 5);
        Team ninjas = f.team(basketball, "Ninjas", 2100, 5);
        Match hoops = f.matchService.scheduleMatch(basketball.getId(), kings.getId(), ninjas.getId(), DAY);

        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Match football = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY);

        assertThrows(IllegalArgumentException.class,
                () -> f.matchService.recordResult(hoops.getId(), 70, 70));
        assertEquals(MatchStatus.SCHEDULED, f.matches.findById(hoops.getId()).orElseThrow().getStatus());

        Match draw = f.matchService.recordResult(football.getId(), 1, 1);
        assertEquals(MatchStatus.COMPLETED, draw.getStatus());
        assertNull(draw.getWinnerTeamId());
    }
}
