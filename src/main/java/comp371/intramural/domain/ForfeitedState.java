package comp371.intramural.domain;

final class ForfeitedState extends FinishedMatchState {
    static final ForfeitedState INSTANCE = new ForfeitedState();

    private ForfeitedState() { }

    @Override
    public MatchStatus status() { return MatchStatus.FORFEITED; }
}
