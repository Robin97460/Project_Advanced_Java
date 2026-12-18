package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.IntStream;

public final class Sea {
    private final int width;
    private final int height;
    private final Animal[] cells;
    private final Random random;
    private final Deque<Population> history = new ArrayDeque<>();
    private long turn;

    /** Creates an empty sea; useful for headless experiments and tests. */
    public Sea(int width, int height, Random random) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Sea dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.random = Objects.requireNonNull(random);
        cells = new Animal[Math.multiplyExact(width, height)];
    }

    public static Sea populated(int width, int height, Random random) {
        return populated(width, height, random, Rules.initialTuna(), Rules.initialSharks());
    }

    public static Sea populated(int width, int height, Random random, double tuna, double sharks) {
        if (!Double.isFinite(tuna) || !Double.isFinite(sharks)
                || tuna < 0 || sharks < 0 || tuna + sharks > 1) {
            throw new IllegalArgumentException("Invalid population proportions");
        }
        Sea sea = new Sea(width, height, random);
        List<Integer> locations = new ArrayList<>(IntStream.range(0, sea.cells.length).boxed().toList());
        Collections.shuffle(locations, random);
        int tunaCount = (int) (sea.cells.length * tuna);
        int sharkCount = (int) (sea.cells.length * sharks);
        for (int i = 0; i < tunaCount + sharkCount; i++) {
            int index = locations.get(i);
            Position position = new Position(index % width, index / width);
            sea.add(i < tunaCount ? new Tuna(position) : new Shark(position));
        }
        sea.recordPopulation();
        return sea;
    }

    public int width() { return width; }
    public int height() { return height; }

    public CellState stateAt(int x, int y) {
        Animal animal = cells[index(new Position(x, y))];
        return animal == null ? CellState.EMPTY : animal.state();
    }

    public void add(Animal animal) {
        Objects.requireNonNull(animal);
        Position position = animal.position();
        if (position.x() < 0 || position.x() >= width || position.y() < 0 || position.y() >= height) {
            throw new IllegalArgumentException("Animal outside the sea");
        }
        int index = index(position);
        if (cells[index] != null) {
            throw new IllegalArgumentException("Cell already occupied");
        }
        cells[index] = animal;
    }

    public void advance() {
        // Snapshot excludes newborns. Identity check excludes animals eaten before their turn.
        List<Animal> actors = new ArrayList<>(Arrays.stream(cells).filter(Objects::nonNull).toList());
        Collections.shuffle(actors, random);
        for (Animal animal : actors) {
            if (cells[index(animal.position())] == animal) {
                animal.act(this);
            }
        }
        turn++;
        recordPopulation();
    }

    public Population population() {
        Population totals = Arrays.stream(cells).filter(Objects::nonNull)
                .map(Animal::population).reduce(new Population(turn, 0, 0, 0), Population::plus);
        return new Population(turn, totals.tuna(), totals.sharks(), cells.length - totals.tuna() - totals.sharks());
    }

    public List<Population> history() { return List.copyOf(history); }

    public List<Position> neighbors(Position position) {
        return List.of(new Position(Math.floorMod(position.x() - 1, width), position.y()),
                new Position((position.x() + 1) % width, position.y()),
                new Position(position.x(), Math.floorMod(position.y() - 1, height)),
                new Position(position.x(), (position.y() + 1) % height))
                .stream().distinct().filter(p -> !p.equals(position)).toList();
    }

    Optional<Position> randomEmptyNeighbor(Position origin) {
        return randomNeighbor(origin, Objects::isNull);
    }

    Optional<Position> randomEdibleNeighbor(Position origin) {
        return randomNeighbor(origin, animal -> animal != null && animal.edible());
    }

    private Optional<Position> randomNeighbor(Position origin, Predicate<Animal> eligible) {
        List<Position> candidates = neighbors(origin).stream()
                .filter(position -> eligible.test(cells[index(position)])).toList();
        return candidates.isEmpty() ? Optional.empty() : Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    void move(Animal animal, Position destination) {
        if (cells[index(destination)] != null) {
            throw new IllegalStateException("Cannot move into an occupied cell");
        }
        remove(animal);
        animal.moveTo(destination);
        cells[index(destination)] = animal;
    }

    void eatAndMove(Animal animal, Position destination) {
        cells[index(destination)] = null;
        move(animal, destination);
    }

    void remove(Animal animal) { cells[index(animal.position())] = null; }

    private int index(Position position) {
        return Math.floorMod(position.y(), height) * width + Math.floorMod(position.x(), width);
    }

    private void recordPopulation() {
        history.addLast(population());
        if (history.size() > Rules.historyLength()) {
            history.removeFirst();
        }
    }
}
