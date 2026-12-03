package comp371.intramural.domain;

final class CancelledState extends FinishedMatchState {
    static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() { }

    @Override
    public MatchStatus status() { return MatchStatus.CANCELLED; }
}
