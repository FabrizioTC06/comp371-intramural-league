package comp371.intramural.ui;

import comp371.intramural.service.SampleDataLoader;
import comp371.intramural.domain.League;
import comp371.intramural.domain.Match;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Sport;
import comp371.intramural.domain.Team;
import comp371.intramural.domain.TeamStanding;
import comp371.intramural.service.LeagueService;
import comp371.intramural.service.MatchService;
import comp371.intramural.service.StandingsService;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ConsoleUI {
    private final LeagueService leagueService;
    private final MatchService matchService;
    private final StandingsService standingsService;
    private final SampleDataLoader sampleDataLoader;
    private final Scanner in;
    private final PrintStream out;

    public ConsoleUI(LeagueService leagueService, MatchService matchService, StandingsService standingsService,
                     SampleDataLoader sampleDataLoader, Scanner in, PrintStream out) {
        this.leagueService = leagueService;
        this.matchService = matchService;
        this.standingsService = standingsService;
        this.sampleDataLoader = sampleDataLoader;
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("=== Campus Intramural League Manager ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                break;
            }
            try {
                switch (choice.trim()) {
                    case "1" -> createLeague();
                    case "2" -> registerTeam();
                    case "3" -> scheduleMatch();
                    case "4" -> recordResult();
                    case "5" -> forfeitMatch();
                    case "6" -> cancelMatch();
                    case "7" -> showStandings();
                    case "8" -> showLeagueDetails();
                    case "9" -> loadSampleData();
                    case "0" -> running = false;
                    default -> out.println("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                out.println("REJECTED: " + e.getMessage());
            }
        }
        out.println("Goodbye.");
    }

    private void printMenu() {
        out.println();
        out.println("1. Create league");
        out.println("2. Register team");
        out.println("3. Schedule match");
        out.println("4. Record match result");
        out.println("5. Forfeit match");
        out.println("6. Cancel match");
        out.println("7. View standings");
        out.println("8. View teams and matches");
        out.println("9. Load sample data");
        out.println("0. Exit");
    }

    private void createLeague() {
        String name = readLine("League name: ");
        Sport sport = choose("Sport", List.of(Sport.values()), Sport::name);
        League league = leagueService.createLeague(name, sport);
        out.println("League created: " + league);
    }

    private void registerTeam() {
        League league = chooseLeague();
        String teamName = readLine("Team name: ");
        String rosterLine = readLine("Players (studentId:name, separated by commas): ");
        Team team = leagueService.registerTeam(league.getId(), teamName, parsePlayers(rosterLine));
        out.println("Team registered: " + team);
    }

    private void scheduleMatch() {
        League league = chooseLeague();
        List<Team> teams = leagueService.listTeams(league.getId());
        Team home = choose("Home team", teams, Team::getName);
        Team away = choose("Away team", teams, Team::getName);
        LocalDate date = readDate("Date (YYYY-MM-DD): ");
        Match match = matchService.scheduleMatch(league.getId(), home.getId(), away.getId(), date);
        out.println("Match scheduled: " + home.getName() + " vs " + away.getName() + " on " + match.getDate());
    }

    private void recordResult() {
        League league = chooseLeague();
        Map<String, String> names = teamNames(league);
        Match match = chooseMatch(league, names);
        int homeScore = readInt(names.get(match.getHomeTeamId()) + " score: ");
        int awayScore = readInt(names.get(match.getAwayTeamId()) + " score: ");
        Match updated = matchService.recordResult(match.getId(), homeScore, awayScore);
        out.println("Result saved: " + describe(updated, names));
    }

    private void forfeitMatch() {
        League league = chooseLeague();
        Map<String, String> names = teamNames(league);
        Match match = chooseMatch(league, names);
        String forfeiting = choose("Team that forfeits",
                List.of(match.getHomeTeamId(), match.getAwayTeamId()), names::get);
        Match updated = matchService.forfeitMatch(match.getId(), forfeiting);
        out.println("Forfeit saved: " + describe(updated, names));
    }

    private void cancelMatch() {
        League league = chooseLeague();
        Map<String, String> names = teamNames(league);
        Match match = chooseMatch(league, names);
        Match updated = matchService.cancelMatch(match.getId());
        out.println("Match cancelled: " + describe(updated, names));
    }

    private void showStandings() {
        League league = chooseLeague();
        List<TeamStanding> table = standingsService.getStandings(league.getId());
        out.println();
        out.println("Standings - " + league);
        out.printf("%-3s %-20s %3s %3s %3s %3s %5s %4s%n", "#", "Team", "P", "W", "D", "L", "+/-", "Pts");
        int position = 1;
        for (TeamStanding row : table) {
            out.printf("%-3d %-20s %3d %3d %3d %3d %5d %4d%n", position++, row.getTeamName(), row.getPlayed(),
                    row.getWins(), row.getDraws(), row.getLosses(), row.getScoreDifference(), row.getPoints());
        }
    }

    private void showLeagueDetails() {
        League league = chooseLeague();
        Map<String, String> names = teamNames(league);
        out.println();
        out.println("Teams - " + league);
        for (Team team : leagueService.listTeams(league.getId())) {
            out.println("  " + team);
        }
        out.println("Matches:");
        for (Match match : matchService.listMatches(league.getId())) {
            out.println("  " + describe(match, names));
        }
    }

    private void loadSampleData() {
        if (sampleDataLoader.loadIfEmpty()) {
            out.println("Sample leagues, teams and matches loaded.");
        } else {
            out.println("Data already exists; sample data was not loaded again.");
        }
    }

    private League chooseLeague() {
        return choose("League", leagueService.listLeagues(), League::toString);
    }

    private Match chooseMatch(League league, Map<String, String> names) {
        return choose("Match", matchService.listMatches(league.getId()), m -> describe(m, names));
    }

    private Map<String, String> teamNames(League league) {
        return leagueService.listTeams(league.getId()).stream()
                .collect(Collectors.toMap(Team::getId, Team::getName));
    }

    private String describe(Match match, Map<String, String> names) {
        String text = match.getDate() + "  " + names.get(match.getHomeTeamId()) + " vs "
                + names.get(match.getAwayTeamId()) + "  [" + match.getStatus() + "]";
        if (match.getHomeScore() != null) {
            text += "  " + match.getHomeScore() + "-" + match.getAwayScore();
        }
        if (match.getWinnerTeamId() != null) {
            text += "  winner: " + names.get(match.getWinnerTeamId());
        }
        return text;
    }

    private <T> T choose(String label, List<T> options, Function<T, String> display) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("No " + label.toLowerCase() + " available yet.");
        }
        out.println(label + ":");
        for (int i = 0; i < options.size(); i++) {
            out.println("  " + (i + 1) + ") " + display.apply(options.get(i)));
        }
        int index = readInt("Select " + label.toLowerCase() + " number: ");
        if (index < 1 || index > options.size()) {
            throw new IllegalArgumentException("Invalid selection.");
        }
        return options.get(index - 1);
    }

    private List<Player> parsePlayers(String line) {
        List<Player> players = new ArrayList<>();
        if (line == null || line.isBlank()) {
            return players;
        }
        for (String entry : line.split(",")) {
            String[] parts = entry.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid player entry '" + entry.trim() + "'. Use studentId:name.");
            }
            players.add(new Player(parts[0], parts[1]));
        }
        return players;
    }

    private String readLine(String prompt) {
        out.print(prompt);
        return in.hasNextLine() ? in.nextLine() : null;
    }

    private int readInt(String prompt) {
        String value = readLine(prompt);
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a whole number.");
        }
    }

    private LocalDate readDate(String prompt) {
        String value = readLine(prompt);
        try {
            return LocalDate.parse(value == null ? "" : value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Please enter the date as YYYY-MM-DD.");
        }
    }
}
