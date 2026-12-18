package model;

import java.util.List;
import java.util.Random;

public final class Ghost extends Monster {
    Ghost(Position position) { super(position, Rules.ghostHealth()); }

    @Override public char getSymbol() { return 'f'; }

    @Override Position chooseDestination(List<Position> candidates, Position hero, Random random) {
        Position closest = getPosition();
        for (Position candidate : candidates) {
            if (candidate.distanceTo(hero) < closest.distanceTo(hero)) {
                closest = candidate;
            }
        }
        return closest;
    }
}
