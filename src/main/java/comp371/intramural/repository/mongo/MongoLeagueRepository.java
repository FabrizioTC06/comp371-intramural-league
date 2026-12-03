package comp371.intramural.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import comp371.intramural.domain.League;
import comp371.intramural.domain.Sport;
import comp371.intramural.repository.LeagueRepository;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoLeagueRepository implements LeagueRepository {
    private final MongoCollection<Document> collection;

    public MongoLeagueRepository(MongoDatabase database) {
        this.collection = database.getCollection("leagues");
    }

    @Override
    public void save(League league) {
        collection.insertOne(new Document("_id", league.getId())
                .append("name", league.getName())
                .append("sport", league.getSport().name()));
    }

    @Override
    public Optional<League> findById(String id) {
        return Optional.ofNullable(collection.find(eq("_id", id)).first()).map(this::toLeague);
    }

    @Override
    public List<League> findAll() {
        List<League> leagues = new ArrayList<>();
        for (Document document : collection.find()) {
            leagues.add(toLeague(document));
        }
        return leagues;
    }

    private League toLeague(Document document) {
        return new League(
                document.getString("_id"),
                document.getString("name"),
                Sport.valueOf(document.getString("sport")));
    }
}
