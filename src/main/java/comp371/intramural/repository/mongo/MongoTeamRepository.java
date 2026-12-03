package comp371.intramural.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import comp371.intramural.domain.Player;
import comp371.intramural.domain.Team;
import comp371.intramural.repository.TeamRepository;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoTeamRepository implements TeamRepository {
    private final MongoCollection<Document> collection;

    public MongoTeamRepository(MongoDatabase database) {
        this.collection = database.getCollection("teams");
    }

    @Override
    public void save(Team team) {
        List<Document> players = new ArrayList<>();
        for (Player player : team.getPlayers()) {
            players.add(new Document("studentId", player.getStudentId()).append("name", player.getName()));
        }
        collection.insertOne(new Document("_id", team.getId())
                .append("leagueId", team.getLeagueId())
                .append("name", team.getName())
                .append("players", players));
    }

    @Override
    public Optional<Team> findById(String id) {
        return Optional.ofNullable(collection.find(eq("_id", id)).first()).map(this::toTeam);
    }

    @Override
    public List<Team> findByLeagueId(String leagueId) {
        List<Team> teams = new ArrayList<>();
        for (Document document : collection.find(eq("leagueId", leagueId))) {
            teams.add(toTeam(document));
        }
        return teams;
    }

    private Team toTeam(Document document) {
        List<Player> players = new ArrayList<>();
        for (Document player : document.getList("players", Document.class)) {
            players.add(new Player(player.getString("studentId"), player.getString("name")));
        }
        return new Team(
                document.getString("_id"),
                document.getString("leagueId"),
                document.getString("name"),
                players);
    }
}
