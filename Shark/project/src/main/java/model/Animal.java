package model;

public abstract class Animal {
    private Position position;
    private int breedingAge;

    protected Animal(Position position) {
        this.position = position;
    }

    public final Position position() { return position; }

    final void moveTo(Position destination) { position = destination; }

    public abstract void act(Sea sea);
    public abstract CellState state();
    protected abstract Animal offspring(Position birthplace);
    protected abstract int breedingPeriod();
    abstract Population population();

    public boolean edible() { return false; }

    protected final void growOlder() { breedingAge++; }

    protected final void reproduceAfterMoving(Sea sea, Position origin) {
        if (!origin.equals(position) && breedingAge >= breedingPeriod()) {
            sea.add(offspring(origin));
            breedingAge = 0;
        }
    }
}
