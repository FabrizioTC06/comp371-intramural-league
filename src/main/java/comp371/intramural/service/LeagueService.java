package comp371.intramural.service;

import comp371.intramural.domain.League;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.rules.SportRules;
import comp371.intramural.domain.rules.SportRulesRegistry;
import comp371.intramural.repository.LeagueRepository;
import comp371.intramural.repository.TeamRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LeagueService {
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final SportRulesRegistry rulesRegistry;

    public LeagueService(LeagueRepository leagueRepository, TeamRepository teamRepository,
                         SportRulesRegistry rulesRegistry) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.rulesRegistry = rulesRegistry;
    }

    public League createLeague(String name, Sport sport) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("League name is required.");
        }
        League league = new League(IdGenerator.newId(), name.trim(), sport);
        leagueRepository.save(league);
        return league;
    }

    public Team registerTeam(String leagueId, String teamName, List<Player> players) {
        League league = findLeague(leagueId);
        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Team name is required.");
        }

        SportRules rules = rulesRegistry.rulesFor(league.getSport());
        if (players.size() < rules.minRosterSize() || players.size() > rules.maxRosterSize()) {
            throw new IllegalArgumentException(league.getSport() + " teams must have between "
                    + rules.minRosterSize() + " and " + rules.maxRosterSize() + " players (got "
                    + players.size() + ").");
        }

        Set<Player> uniquePlayers = new HashSet<>(players);
        if (uniquePlayers.size() != players.size()) {
            throw new IllegalArgumentException("The roster lists the same student more than once.");
        }

        List<Team> existingTeams = teamRepository.findByLeagueId(leagueId);
        for (Team existing : existingTeams) {
            if (existing.getName().equalsIgnoreCase(teamName.trim())) {
                throw new IllegalArgumentException("A team named '" + teamName.trim() + "' already exists in this league.");
            }
            for (Player player : players) {
                if (existing.hasPlayer(player.getStudentId())) {
                    throw new IllegalArgumentException("Student " + player.getStudentId()
                            + " is already on team '" + existing.getName() + "' in this league.");
                }
            }
        }

        Team team = new Team(IdGenerator.newId(), leagueId, teamName.trim(), players);
        teamRepository.save(team);
        return team;
    }

    public List<League> listLeagues() {
        return leagueRepository.findAll();
    }

    public List<Team> listTeams(String leagueId) {
        return teamRepository.findByLeagueId(leagueId);
    }

    public League findLeague(String leagueId) {
        return leagueRepository.findById(leagueId)
                .orElseThrow(() -> new IllegalArgumentException("League not found: " + leagueId));
    }
}
