package model;

public final class Tuna extends Animal {
    public Tuna(Position position) { super(position); }

    @Override
    public void act(Sea sea) {
        growOlder();
        Position origin = position();
        sea.randomEmptyNeighbor(origin).ifPresent(destination -> sea.move(this, destination));
        reproduceAfterMoving(sea, origin);
    }

    @Override public boolean edible() { return true; }
    @Override public CellState state() { return CellState.TUNA; }
    @Override protected Animal offspring(Position position) { return new Tuna(position); }
    @Override protected int breedingPeriod() { return Rules.tunaBreeding(); }
    @Override Population population() { return new Population(0, 1, 0, 0); }
}
