package model;

import java.util.List;
import java.util.Random;

public final class Goblin extends Monster {
    Goblin(Position position) { super(position, Rules.goblinHealth()); }

    @Override public char getSymbol() { return 'g'; }

    @Override Position chooseDestination(List<Position> candidates, Position hero, Random random) {
        return candidates.isEmpty() ? getPosition() : candidates.get(random.nextInt(candidates.size()));
    }
}
