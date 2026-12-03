package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeagueServiceTest {

    @Test
    void registerTeamAcceptsRosterWithinSportLimits() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);

        Team team = f.team(soccer, "Fraser Falcons", 1000, 7);

        assertEquals(1, f.leagueService.listTeams(soccer.getId()).size());
        assertEquals(7, team.getPlayers().size());
    }

    @Test
    void registerTeamRejectsRosterOutsideSportLimits() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        League basketball = f.league(Sport.BASKETBALL);

        assertThrows(IllegalArgumentException.class,
                () -> f.team(soccer, "Too Small FC", 1000, 6));
        assertThrows(IllegalArgumentException.class,
                () -> f.team(basketball, "Too Many Hoopers", 2000, 11));
        assertTrue(f.leagueService.listTeams(soccer.getId()).isEmpty());
    }

    @Test
    void registerTeamRejectsStudentAlreadyOnAnotherTeamInSameLeague() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        f.team(soccer, "Fraser Falcons", 1000, 7);

        List<Player> roster = new ArrayList<>(TestFixture.roster(1100, 6));
        roster.add(new Player("S1003", "Already a Falcon"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> f.leagueService.registerTeam(soccer.getId(), "Cascade United", roster));
        assertTrue(error.getMessage().contains("S1003"));
    }

    @Test
    void registerTeamRejectsDuplicateTeamNameInSameLeague() {
        TestFixture f = new TestFixture();
        League soccer = f.league(Sport.SOCCER);
        f.team(soccer, "Fraser Falcons", 1000, 7);

        assertThrows(IllegalArgumentException.class,
                () -> f.team(soccer, "fraser falcons", 1100, 7));
    }
}
