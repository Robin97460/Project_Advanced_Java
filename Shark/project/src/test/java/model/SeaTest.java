package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SeaTest {
    @Test
    void initializationUsesExactDefaultProportions() {
        Sea sea = Sea.populated(20, 10, new Random(42));

        assertEquals(20, sea.width());
        assertEquals(10, sea.height());
        assertEquals(new Population(0, 60, 6, 134), sea.population());
        assertEquals(List.of(sea.population()), sea.history());
        assertGridMatchesPopulation(sea);
    }

    @Test
    void initializationTruncatesEachCustomProportionSeparately() {
        Sea sea = Sea.populated(3, 3, new Random(42), 0.30, 0.20);

        assertEquals(new Population(0, 2, 1, 6), sea.population());
        assertGridMatchesPopulation(sea);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 17, 2026})
    void sharksWithoutTunaDieOnExactlyTheThirdTurn(long seed) {
        Sea sea = Sea.populated(4, 3, new Random(seed), 0, 0.5);

        for (int turn = 1; turn <= 2; turn++) {
            sea.advance();
            assertEquals(new Population(turn, 0, 6, 6), sea.population());
        }
        sea.advance();

        assertEquals(new Population(3, 0, 0, 12), sea.population());
        assertGridMatchesPopulation(sea);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 17, 2026})
    void tunaAloneFillASmallSeaAndRemainStable(long seed) {
        Sea sea = new Sea(2, 2, new Random(seed));
        sea.add(new Tuna(new Position(0, 0)));

        for (int turn = 0; turn < 30; turn++) {
            sea.advance();
            assertGridMatchesPopulation(sea);
        }

        assertEquals(new Population(30, 4, 0, 0), sea.population());
        for (int turn = 31; turn <= 40; turn++) {
            sea.advance();
            assertEquals(new Population(turn, 4, 0, 0), sea.population());
        }
    }

    @ParameterizedTest
    @MethodSource("smallToroidalSeas")
    void toroidalNeighborsAreDistinctAndExcludeTheOrigin(
            int width, int height, Position origin, Set<Position> expected) {
        Sea sea = new Sea(width, height, new Random(42));

        List<Position> neighbors = sea.neighbors(origin);

        assertEquals(expected, new HashSet<>(neighbors));
        assertEquals(expected.size(), neighbors.size());
        assertFalse(neighbors.contains(origin));
    }

    private static Stream<Arguments> smallToroidalSeas() {
        return Stream.of(
                Arguments.of(1, 1, new Position(0, 0), Set.of()),
                Arguments.of(1, 2, new Position(0, 0), Set.of(new Position(0, 1))),
                Arguments.of(2, 1, new Position(1, 0), Set.of(new Position(0, 0))),
                Arguments.of(2, 2, new Position(0, 0),
                        Set.of(new Position(1, 0), new Position(0, 1))),
                Arguments.of(1, 3, new Position(0, 0),
                        Set.of(new Position(0, 2), new Position(0, 1))),
                Arguments.of(3, 1, new Position(0, 0),
                        Set.of(new Position(2, 0), new Position(1, 0))),
                Arguments.of(3, 3, new Position(0, 0),
                        Set.of(new Position(2, 0), new Position(1, 0),
                                new Position(0, 2), new Position(0, 1))));
    }

    @Test
    void tunaReproducesOnTheThirdTurnAtItsPreviousPosition() {
        Sea sea = new Sea(6, 1, new Random(42));
        Tuna parent = new Tuna(new Position(0, 0));
        sea.add(parent);

        sea.advance();
        assertEquals(1, sea.population().tuna());
        sea.advance();
        assertEquals(1, sea.population().tuna());
        Position birthplace = parent.position();
        sea.advance();

        assertNotEquals(birthplace, parent.position());
        assertEquals(CellState.TUNA, sea.stateAt(birthplace.x(), birthplace.y()));
        assertEquals(new Population(3, 2, 0, 4), sea.population());
    }

    @Test
    void newbornDoesNotActUntilTheFollowingTurn() {
        Sea sea = new Sea(8, 1, new Random(42));
        List<CountingAnimal> family = new ArrayList<>();
        CountingAnimal parent = new CountingAnimal(new Position(0, 0), 3, family);
        sea.add(parent);

        sea.advance();
        sea.advance();
        assertEquals(1, family.size());
        Position birthplace = parent.position();
        sea.advance();

        assertEquals(2, family.size());
        CountingAnimal newborn = family.get(1);
        assertEquals(3, parent.actions);
        assertEquals(0, newborn.actions);
        assertEquals(birthplace, newborn.position());

        sea.advance();
        assertEquals(4, parent.actions);
        assertEquals(1, newborn.actions);
    }

    @Test
    void movingAnimalActsOnlyOncePerTurn() {
        Sea sea = new Sea(2, 1, new Random(42));
        CountingAnimal animal = new CountingAnimal(
                new Position(0, 0), Integer.MAX_VALUE, new ArrayList<>());
        sea.add(animal);

        sea.advance();

        assertEquals(1, animal.actions);
        assertEquals(new Position(1, 0), animal.position());
        assertEquals(CellState.EMPTY, sea.stateAt(0, 0));
        assertEquals(new Population(1, 1, 0, 1), sea.population());
    }

    @Test
    void sharkPrefersPreyOverAnEmptyNeighborAndResetsHunger() {
        Sea sea = new Sea(7, 1, new Random(42));
        Shark shark = new Shark(new Position(0, 0));
        sea.add(shark);
        shark.act(sea);
        shark.act(sea);
        Position origin = shark.position();
        Position prey = sea.randomEmptyNeighbor(origin).orElseThrow();
        sea.add(new Tuna(prey));

        assertTrue(sea.randomEmptyNeighbor(origin).isPresent());
        assertEquals(prey, sea.randomEdibleNeighbor(origin).orElseThrow());
        shark.act(sea);

        assertEquals(prey, shark.position());
        assertEquals(CellState.EMPTY, sea.stateAt(origin.x(), origin.y()));
        assertEquals(new Population(0, 0, 1, 6), sea.population());
        assertTrue(sea.randomEdibleNeighbor(shark.position()).isEmpty());
        shark.act(sea);
        assertEquals(1, sea.population().sharks());
        shark.act(sea);
        assertEquals(1, sea.population().sharks());
        shark.act(sea);
        assertEquals(new Population(0, 0, 0, 7), sea.population());
    }

    @Test
    void sharkReproducesAfterTenTurnsAndThenResetsItsBreedingAge() {
        Sea sea = new Sea(30, 1, new Random(42));
        Shark parent = new Shark(new Position(0, 0));
        sea.add(parent);
        for (int age = 1; age <= 20; age++) {
            Position origin = parent.position();
            Position food = sea.randomEmptyNeighbor(origin).orElseThrow();
            sea.add(new Tuna(food));
            parent.act(sea);
            assertEquals(food, parent.position());
            if (age % 10 == 0) {
                assertEquals(CellState.SHARK, sea.stateAt(origin.x(), origin.y()));
            } else {
                assertEquals(CellState.EMPTY, sea.stateAt(origin.x(), origin.y()));
            }
            assertEquals(1 + age / 10, sea.population().sharks());
        }
    }

    @Test
    void blockedTunaKeepsItsBreedingAgeUntilItCanMove() {
        Sea sea = new Sea(2, 1, new Random(42));
        Tuna parent = new Tuna(new Position(0, 0));
        Tuna blocker = new Tuna(new Position(1, 0));
        sea.add(parent);
        sea.add(blocker);
        for (int age = 0; age < 5; age++) {
            parent.act(sea);
            assertEquals(new Position(0, 0), parent.position());
            assertEquals(2, sea.population().tuna());
        }
        sea.remove(blocker);
        parent.act(sea);
        assertEquals(new Position(1, 0), parent.position());
        assertEquals(CellState.TUNA, sea.stateAt(0, 0));
        assertEquals(2, sea.population().tuna());
    }

    @Test
    void cannotPlaceTwoAnimalsInTheSameCell() {
        Sea sea = new Sea(2, 2, new Random(42));
        sea.add(new Tuna(new Position(0, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> sea.add(new Shark(new Position(0, 0))));
        assertEquals(new Population(0, 1, 0, 3), sea.population());
    }

    @Test
    void animalEatenBeforeItsScheduledTurnDoesNotAct() {
        // Seed 0 keeps the two actors in grid order: predator, then prey.
        Sea sea = new Sea(2, 1, new Random(0));
        Shark shark = new Shark(new Position(0, 0));
        CountingAnimal prey = new CountingAnimal(
                new Position(1, 0), Integer.MAX_VALUE, new ArrayList<>());
        sea.add(shark);
        sea.add(prey);

        sea.advance();

        assertEquals(0, prey.actions);
        assertEquals(new Position(1, 0), shark.position());
        assertEquals(CellState.SHARK, sea.stateAt(1, 0));
        assertEquals(new Population(1, 0, 1, 1), sea.population());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 17, 2026})
    void simulationPreservesPopulationInvariantsAndOnlyTheLatest300Records(long seed) {
        Sea sea = Sea.populated(20, 15, new Random(seed));
        List<Population> expectedHistory = new ArrayList<>();
        expectedHistory.add(sea.population());
        List<Population> initialSnapshot = sea.history();
        assertGridMatchesPopulation(sea);

        for (int turn = 1; turn <= 650; turn++) {
            sea.advance();
            assertEquals(turn, sea.population().turn());
            assertGridMatchesPopulation(sea);
            expectedHistory.add(sea.population());
            assertEquals(expectedHistory.subList(Math.max(0, expectedHistory.size() - 300),
                    expectedHistory.size()), sea.history());
        }

        assertEquals(300, sea.history().size());
        assertEquals(351, sea.history().get(0).turn());
        assertEquals(sea.population(), sea.history().get(299));
        assertEquals(List.of(expectedHistory.get(0)), initialSnapshot);
        assertThrows(UnsupportedOperationException.class, () -> sea.history().clear());
    }

    private static void assertGridMatchesPopulation(Sea sea) {
        EnumMap<CellState, Integer> counts = new EnumMap<>(CellState.class);
        for (int y = 0; y < sea.height(); y++) {
            for (int x = 0; x < sea.width(); x++) {
                counts.merge(sea.stateAt(x, y), 1, Integer::sum);
            }
        }
        Population population = sea.population();
        assertAll(
                () -> assertTrue(population.tuna() >= 0),
                () -> assertTrue(population.sharks() >= 0),
                () -> assertTrue(population.empty() >= 0),
                () -> assertEquals(sea.width() * sea.height(),
                        population.tuna() + population.sharks() + population.empty()),
                () -> assertEquals(counts.getOrDefault(CellState.TUNA, 0).intValue(), population.tuna()),
                () -> assertEquals(counts.getOrDefault(CellState.SHARK, 0).intValue(), population.sharks()),
                () -> assertEquals(counts.getOrDefault(CellState.EMPTY, 0).intValue(), population.empty()));
    }

    private static final class CountingAnimal extends Animal {
        private final int period;
        private final List<CountingAnimal> family;
        private int actions;

        private CountingAnimal(Position position, int period, List<CountingAnimal> family) {
            super(position);
            this.period = period;
            this.family = family;
            family.add(this);
        }

        @Override
        public void act(Sea sea) {
            actions++;
            growOlder();
            Position origin = position();
            sea.randomEmptyNeighbor(origin).ifPresent(destination -> sea.move(this, destination));
            reproduceAfterMoving(sea, origin);
        }

        @Override public CellState state() { return CellState.TUNA; }
        @Override public boolean edible() { return true; }
        @Override protected int breedingPeriod() { return period; }
        @Override Population population() { return new Population(0, 1, 0, 0); }
        @Override protected Animal offspring(Position birthplace) {
            return new CountingAnimal(birthplace, period, family);
        }
    }
}
