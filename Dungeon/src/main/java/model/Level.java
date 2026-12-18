package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Parses the text once; all subsequent interactions use polymorphism. */
public final class Level {
    private static final String DEFAULT_LAYOUT = """
            #########################
            #H..#.....#...G#....g...#
            #.#.#.###.#.##.#.####.#.#
            #.#...#K#...#..#....#.#.#
            #.#####.#####.###.#.#.#.#
            #...g...#...#.....#.#G#.#
            ###.###.#.#.#####.#.###.#
            #G#.#...#.#...P.#.#.....#
            #.#.#.###.#####.#.#####D#
            #...#.....#...#.#...#..f#
            #.#######.#.#.#.###.#.#.#
            #.....f.#...#.#...#.#.#.#
            #.###.#.#####.###.#.#.#P#
            #..P#.#.......#G..#..##E#
            #########################
            """;

    private final Tile[][] tiles;
    private final Map<Position, Item> items = new HashMap<>();
    private final List<Monster> monsters = new ArrayList<>();
    private Hero hero;

    Level(String layout) {
        List<String> lines = layout.strip().lines().toList();
        if (lines.isEmpty() || lines.get(0).isEmpty()) {
            throw new IllegalArgumentException("Le niveau est vide.");
        }
        int width = lines.get(0).length();
        tiles = new Tile[lines.size()][width];
        for (int row = 0; row < lines.size(); row++) {
            if (lines.get(row).length() != width) {
                throw new IllegalArgumentException("Le niveau doit etre rectangulaire : ligne " + (row + 1));
            }
            for (int column = 0; column < width; column++) {
                Position position = new Position(column, row);
                tiles[row][column] = parse(lines.get(row).charAt(column), position);
            }
        }
        if (hero == null) {
            throw new IllegalArgumentException("Le niveau doit contenir un heros.");
        }
    }

    static String defaultLayout() { return DEFAULT_LAYOUT; }

    private Tile parse(char symbol, Position position) {
        switch (symbol) {
            case '#': return new Wall();
            case '.': return new Floor();
            case 'D': return new Door();
            case 'E': return new Exit();
            case 'H':
                if (hero != null) {
                    throw new IllegalArgumentException("Un seul heros est autorise.");
                }
                hero = new Hero(position);
                break;
            case 'K': items.put(position, new Key()); break;
            case 'G': items.put(position, new Gold()); break;
            case 'P': items.put(position, new Potion()); break;
            case 'g': monsters.add(new Goblin(position)); break;
            case 'f': monsters.add(new Ghost(position)); break;
            default: throw new IllegalArgumentException("Caractere inconnu : " + symbol);
        }
        return new Floor();
    }

    int getWidth() { return tiles[0].length; }
    int getHeight() { return tiles.length; }
    Hero getHero() { return hero; }
    List<Monster> getMonsters() { return List.copyOf(monsters); }
    Item getItem(Position position) { return items.get(position); }
    Item removeItem(Position position) { return items.remove(position); }
    void removeMonster(Monster monster) { monsters.remove(monster); }

    boolean contains(Position position) {
        return position.column() >= 0 && position.column() < getWidth()
                && position.row() >= 0 && position.row() < getHeight();
    }

    Tile getTile(Position position) {
        if (!contains(position)) {
            throw new IndexOutOfBoundsException("Case hors du niveau : " + position);
        }
        return tiles[position.row()][position.column()];
    }

    Monster monsterAt(Position position) {
        for (Monster monster : monsters) {
            if (monster.getPosition().equals(position)) {
                return monster;
            }
        }
        return null;
    }
}
