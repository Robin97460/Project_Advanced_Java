package model;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Owns the turn sequence; it has no dependency on a window or keyboard. */
public final class Game {
    private final String layout;
    private final Random random;
    private Level level;
    private int turn;
    private int defeatedMonsters;
    private GameStatus status;

    public Game() { this(Level.defaultLayout(), new Random()); }

    /** A custom layout and random source also allow deterministic headless tests. */
    public Game(String layout, Random random) {
        this.layout = Objects.requireNonNull(layout);
        this.random = Objects.requireNonNull(random);
        restart();
    }

    public void restart() {
        level = new Level(layout);
        turn = 0;
        defeatedMonsters = 0;
        status = GameStatus.RUNNING;
    }

    public int getWidth() { return level.getWidth(); }
    public int getHeight() { return level.getHeight(); }
    public int getTurn() { return turn; }
    public int getDefeatedMonsters() { return defeatedMonsters; }
    public Hero getHero() { return level.getHero(); }
    public List<Monster> getMonsters() { return level.getMonsters(); }
    public Tile getTile(Position position) { return level.getTile(position); }
    public Item getItem(Position position) { return level.getItem(position); }
    public GameStatus getStatus() { return status; }

    public void move(Direction direction) {
        Objects.requireNonNull(direction);
        if (status != GameStatus.RUNNING) {
            return;
        }
        turn++;
        Position destination = getHero().getPosition().neighbor(direction);
        if (level.contains(destination)) {
            Monster monster = level.monsterAt(destination);
            if (monster != null) {
                monster.hurt();
                if (monster.getHealth() == 0) {
                    level.removeMonster(monster);
                    defeatedMonsters++;
                }
            } else {
                Tile tile = level.getTile(destination);
                if (tile.enter(getHero())) {
                    getHero().moveTo(destination);
                    Item item = level.removeItem(destination);
                    if (item != null) {
                        item.collect(getHero());
                    }
                    tile.onArrival(this);
                }
            }
        }
        monstersAct();
    }

    public void waitTurn() {
        if (status != GameStatus.RUNNING) {
            return;
        }
        turn++;
        monstersAct();
    }

    private void monstersAct() {
        for (Monster monster : level.getMonsters()) {
            if (status != GameStatus.RUNNING) {
                break;
            }
            monster.act(this, random);
        }
    }

    boolean canMonsterEnter(Position position) {
        return level.contains(position) && level.getTile(position).allowsMonster()
                && level.monsterAt(position) == null;
    }

    void hurtHero() {
        getHero().hurt();
        if (getHero().getHealth() == 0) {
            status = GameStatus.LOST;
        }
    }

    void win() { status = GameStatus.WON; }
}
