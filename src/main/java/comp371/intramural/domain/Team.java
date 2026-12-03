package comp371.intramural.domain;

import java.util.List;

public class Team {
    private final String id;
    private final String leagueId;
    private final String name;
    private final List<Player> players;

    public Team(String id, String leagueId, String name, List<Player> players) {
        this.id = id;
        this.leagueId = leagueId;
        this.name = name;
        this.players = List.copyOf(players);
    }

    public String getId() { return id; }
    public String getLeagueId() { return leagueId; }
    public String getName() { return name; }
    public List<Player> getPlayers() { return players; }

    public boolean hasPlayer(String studentId) {
        return players.stream().anyMatch(p -> p.getStudentId().equalsIgnoreCase(studentId));
    }

    @Override
    public String toString() { return name + " (" + players.size() + " players)"; }
}
