package comp371.intramural.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.UpdateResult;
import comp371.intramural.domain.Match;
import comp371.intramural.domain.MatchStatus;
import comp371.intramural.repository.MatchRepository;
import org.bson.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoMatchRepository implements MatchRepository {
    private final MongoCollection<Document> collection;

    public MongoMatchRepository(MongoDatabase database) {
        this.collection = database.getCollection("matches");
    }

    @Override
    public void save(Match match) {
        collection.insertOne(toDocument(match));
    }

    @Override
    public Optional<Match> findById(String id) {
        return Optional.ofNullable(collection.find(eq("_id", id)).first()).map(this::toMatch);
    }

    @Override
    public List<Match> findByLeagueId(String leagueId) {
        List<Match> matches = new ArrayList<>();
        for (Document document : collection.find(eq("leagueId", leagueId))) {
            matches.add(toMatch(document));
        }
        return matches;
    }

    @Override
    public void update(Match match) {
        UpdateResult result = collection.replaceOne(eq("_id", match.getId()), toDocument(match));
        if (result.getMatchedCount() == 0) {
            throw new IllegalArgumentException("Match not found: " + match.getId());
        }
    }

    private Document toDocument(Match match) {
        return new Document("_id", match.getId())
                .append("leagueId", match.getLeagueId())
                .append("homeTeamId", match.getHomeTeamId())
                .append("awayTeamId", match.getAwayTeamId())
                .append("date", match.getDate().toString())
                .append("status", match.getStatus().name())
                .append("homeScore", match.getHomeScore())
                .append("awayScore", match.getAwayScore())
                .append("winnerTeamId", match.getWinnerTeamId());
    }

    private Match toMatch(Document document) {
        return new Match(
                document.getString("_id"),
                document.getString("leagueId"),
                document.getString("homeTeamId"),
                document.getString("awayTeamId"),
                LocalDate.parse(document.getString("date")),
                MatchStatus.valueOf(document.getString("status")),
                document.getInteger("homeScore"),
                document.getInteger("awayScore"),
                document.getString("winnerTeamId"));
    }
}
