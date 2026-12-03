package comp371.intramural.domain;

public class League {
    private final String id;
    private final String name;
    private final Sport sport;

    public League(String id, String name, Sport sport) {
        this.id = id;
        this.name = name;
        this.sport = sport;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Sport getSport() { return sport; }

    @Override
    public String toString() { return name + " [" + sport + "]"; }
}
