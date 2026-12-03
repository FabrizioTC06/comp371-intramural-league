package comp371.intramural.domain;

public class TeamStanding {
    private final String teamId;
    private final String teamName;
    private int played;
    private int wins;
    private int draws;
    private int losses;
    private int scoreFor;
    private int scoreAgainst;
    private int points;

    public TeamStanding(String teamId, String teamName) {
        this.teamId = teamId;
        this.teamName = teamName;
    }

    public void addResult(MatchOutcome outcome, int pointsEarned, int scored, int conceded) {
        played++;
        switch (outcome) {
            case WIN -> wins++;
            case DRAW -> draws++;
            case LOSS -> losses++;
        }
        points += pointsEarned;
        scoreFor += scored;
        scoreAgainst += conceded;
    }

    public String getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public int getPlayed() { return played; }
    public int getWins() { return wins; }
    public int getDraws() { return draws; }
    public int getLosses() { return losses; }
    public int getScoreFor() { return scoreFor; }
    public int getScoreAgainst() { return scoreAgainst; }
    public int getScoreDifference() { return scoreFor - scoreAgainst; }
    public int getPoints() { return points; }
}
