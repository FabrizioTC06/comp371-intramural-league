package comp371.intramural.app;

import comp371.intramural.domain.rules.SportRulesRegistry;
import comp371.intramural.repository.LeagueRepository;
import comp371.intramural.repository.MatchRepository;
import comp371.intramural.repository.TeamRepository;
import comp371.intramural.repository.mongo.MongoConnection;
import comp371.intramural.repository.mongo.MongoLeagueRepository;
import comp371.intramural.repository.mongo.MongoMatchRepository;
import comp371.intramural.repository.mongo.MongoTeamRepository;
import comp371.intramural.service.LeagueService;
import comp371.intramural.service.MatchService;
import comp371.intramural.service.SampleDataLoader;
import comp371.intramural.service.StandingsCalculator;
import comp371.intramural.service.StandingsService;
import comp371.intramural.ui.ConsoleUI;

import java.util.Scanner;

public class Main {
    private static final String DEFAULT_DATABASE = "intramural_league";

    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            System.out.println("MONGODB_URI is not set. See README.md for MongoDB configuration.");
            return;
        }
        String databaseName = System.getenv().getOrDefault("MONGODB_DATABASE", DEFAULT_DATABASE);

        try (MongoConnection connection = new MongoConnection(uri, databaseName)) {
            LeagueRepository leagueRepository = new MongoLeagueRepository(connection.database());
            TeamRepository teamRepository = new MongoTeamRepository(connection.database());
            MatchRepository matchRepository = new MongoMatchRepository(connection.database());
            SportRulesRegistry rulesRegistry = SportRulesRegistry.withDefaultRules();

            LeagueService leagueService = new LeagueService(leagueRepository, teamRepository, rulesRegistry);
            MatchService matchService = new MatchService(leagueRepository, teamRepository, matchRepository, rulesRegistry);
            StandingsService standingsService = new StandingsService(leagueRepository, teamRepository,
                    matchRepository, rulesRegistry, new StandingsCalculator());
            SampleDataLoader sampleDataLoader = new SampleDataLoader(leagueService, matchService);

            new ConsoleUI(leagueService, matchService, standingsService, sampleDataLoader,
                    new Scanner(System.in), System.out).run();
        }
    }
}
