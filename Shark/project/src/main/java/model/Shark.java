package model;

import java.util.Optional;

public final class Shark extends Animal {
    private int hunger;

    public Shark(Position position) { super(position); }

    @Override
    public void act(Sea sea) {
        growOlder();
        Position origin = position();
        Optional<Position> prey = sea.randomEdibleNeighbor(origin);
        if (prey.isPresent()) {
            sea.eatAndMove(this, prey.get());
            hunger = 0;
        } else {
            hunger++;
            sea.randomEmptyNeighbor(origin).ifPresent(destination -> sea.move(this, destination));
        }
        // Death takes priority over reproduction: a starving parent leaves no newborn.
        if (hunger >= Rules.starvation()) {
            sea.remove(this);
            return;
        }
        reproduceAfterMoving(sea, origin);
    }

    @Override public CellState state() { return CellState.SHARK; }
    @Override protected Animal offspring(Position position) { return new Shark(position); }
    @Override protected int breedingPeriod() { return Rules.sharkBreeding(); }
    @Override Population population() { return new Population(0, 0, 1, 0); }
}
