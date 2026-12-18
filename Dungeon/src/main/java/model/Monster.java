package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Monster {
    private Position position;
    private int health;

    Monster(Position position, int health) {
        this.position = position;
        this.health = health;
    }

    public Position getPosition() { return position; }
    public int getHealth() { return health; }
    public abstract char getSymbol();

    void hurt() { health = Math.max(0, health - Rules.attackDamage()); }

    abstract Position chooseDestination(List<Position> candidates, Position hero, Random random);

    void act(Game game, Random random) {
        List<Position> candidates = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            Position candidate = position.neighbor(direction);
            if (game.canMonsterEnter(candidate)) {
                candidates.add(candidate);
            }
        }
        Position destination = chooseDestination(candidates, game.getHero().getPosition(), random);
        if (destination.equals(game.getHero().getPosition())) {
            game.hurtHero();
        } else {
            position = destination;
        }
    }
}
