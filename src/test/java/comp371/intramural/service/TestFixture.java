package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.rules.SportRulesRegistry;
import comp371.intramural.repository.memory.InMemoryLeagueRepository;
import comp371.intramural.repository.memory.InMemoryMatchRepository;
import comp371.intramural.repository.memory.InMemoryTeamRepository;

import java.util.ArrayList;
import java.util.List;

class TestFixture {
    final InMemoryLeagueRepository leagues = new InMemoryLeagueRepository();
    final InMemoryTeamRepository teams = new InMemoryTeamRepository();
    final InMemoryMatchRepository matches = new InMemoryMatchRepository();
    final SportRulesRegistry rules = SportRulesRegistry.withDefaultRules();
    final LeagueService leagueService = new LeagueService(leagues, teams, rules);
    final MatchService matchService = new MatchService(leagues, teams, matches, rules);
    final StandingsService standingsService =
            new StandingsService(leagues, teams, matches, rules, new StandingsCalculator());

    League league(Sport sport) {
        return leagueService.createLeague("Test " + sport + " League", sport);
    }

    Team team(League league, String name, int firstStudentNumber, int size) {
        return leagueService.registerTeam(league.getId(), name, roster(firstStudentNumber, size));
    }

    static List<Player> roster(int firstStudentNumber, int size) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int number = firstStudentNumber + i;
            players.add(new Player("S" + number, "Student " + number));
        }
        return players;
    }
}
