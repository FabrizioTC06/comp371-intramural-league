package comp371.intramural.domain;

final class CompletedState extends FinishedMatchState {
    static final CompletedState INSTANCE = new CompletedState();

    private CompletedState() { }

    @Override
    public MatchStatus status() { return MatchStatus.COMPLETED; }
}
