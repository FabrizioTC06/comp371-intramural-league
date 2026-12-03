package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Match;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.TeamStanding;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandingsServiceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    @Test
    void soccerStandingsUseThreePointsForWinAndOneForDraw() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Team c = f.team(soccer, "C", 1200, 7);
        f.matchService.recordResult(f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY).getId(), 3, 0);
        f.matchService.recordResult(f.matchService.scheduleMatch(soccer.getId(), a.getId(), c.getId(), DAY.plusDays(1)).getId(), 1, 1);

        List<TeamStanding> table = f.standingsService.getStandings(soccer.getId());

        assertEquals("A", table.get(0).getTeamName());
        assertEquals(4, table.get(0).getPoints());
        assertEquals("C", table.get(1).getTeamName());
        assertEquals(1, table.get(1).getPoints());
        assertEquals("B", table.get(2).getTeamName());
        assertEquals(0, table.get(2).getPoints());
    }

    @Test
    void basketballStandingsUseTwoPointsForWin() {
        TestFixture f = new TestFixture();
        League basketball = f.league(Sport.BASKETBALL);
        Team kings = f.team(basketball, "Kings", 2000, 5);
        Team ninjas = f.team(basketball, "Ninjas", 2100, 5);
        f.matchService.recordResult(f.matchService.scheduleMatch(basketball.getId(), kings.getId(), ninjas.getId(), DAY).getId(), 64, 70);

        List<TeamStanding> table = f.standingsService.getStandings(basketball.getId());

        assertEquals("Ninjas", table.get(0).getTeamName());
        assertEquals(2, table.get(0).getPoints());
        assertEquals(6, table.get(0).getScoreDifference());
    }

    @Test
    void forfeitGivesWinToOpponentAndCancelledMatchIsIgnored() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        Team a = f.team(soccer, "A", 1000, 7);
        Team b = f.team(soccer, "B", 1100, 7);
        Match forfeited = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY);
        Match cancelled = f.matchService.scheduleMatch(soccer.getId(), a.getId(), b.getId(), DAY.plusDays(7));
        f.matchService.forfeitMatch(forfeited.getId(), a.getId());
        f.matchService.cancelMatch(cancelled.getId());

        List<TeamStanding> table = f.standingsService.getStandings(soccer.getId());

        TeamStanding first = table.get(0);
        assertEquals("B", first.getTeamName());
        assertEquals(3, first.getPoints());
        assertEquals(1, first.getPlayed());
        assertEquals(1, table.get(1).getLosses());
    }
}
