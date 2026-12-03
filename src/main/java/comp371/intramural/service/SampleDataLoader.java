package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SampleDataLoader {
    private final LeagueService leagueService;
    private final MatchService matchService;

    public SampleDataLoader(LeagueService leagueService, MatchService matchService) {
        this.leagueService = leagueService;
        this.matchService = matchService;
    }

    public boolean loadIfEmpty() {
        if (!leagueService.listLeagues().isEmpty()) {
            return false;
        }

        League soccer = leagueService.createLeague("Fall Soccer League", Sport.SOCCER);
        Team falcons = leagueService.registerTeam(soccer.getId(), "Fraser Falcons", roster(1000, 7));
        Team cascades = leagueService.registerTeam(soccer.getId(), "Cascade United", roster(1100, 8));
        Team ravens = leagueService.registerTeam(soccer.getId(), "Valley Ravens", roster(1200, 7));
        Team orcas = leagueService.registerTeam(soccer.getId(), "Abbotsford Orcas", roster(1300, 9));

        LocalDate firstRound = LocalDate.of(2026, 12, 5);
        matchService.scheduleMatch(soccer.getId(), falcons.getId(), cascades.getId(), firstRound);
        matchService.scheduleMatch(soccer.getId(), ravens.getId(), orcas.getId(), firstRound);
        matchService.scheduleMatch(soccer.getId(), falcons.getId(), ravens.getId(), firstRound.plusDays(7));
        matchService.scheduleMatch(soccer.getId(), cascades.getId(), orcas.getId(), firstRound.plusDays(7));

        League basketball = leagueService.createLeague("Winter Basketball League", Sport.BASKETBALL);
        Team hoopers = leagueService.registerTeam(basketball.getId(), "Court Kings", roster(2000, 5));
        Team dunkers = leagueService.registerTeam(basketball.getId(), "Net Ninjas", roster(2100, 6));
        Team ballers = leagueService.registerTeam(basketball.getId(), "Rim Rockets", roster(2200, 5));

        matchService.scheduleMatch(basketball.getId(), hoopers.getId(), dunkers.getId(), firstRound);
        matchService.scheduleMatch(basketball.getId(), dunkers.getId(), ballers.getId(), firstRound.plusDays(3));
        return true;
    }

    private List<Player> roster(int firstNumber, int size) {
        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            int number = firstNumber + i;
            players.add(new Player("S" + number, "Student " + number));
        }
        return players;
    }
}
