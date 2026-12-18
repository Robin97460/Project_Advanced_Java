package model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private Game game(String layout) { return new Game(layout, new Random(0)); }

    @Test
    void providedLevelStartsWithExpectedState() {
        Game game = new Game();
        assertEquals(Rules.columns(), game.getWidth());
        assertEquals(Rules.rows(), game.getHeight());
        assertEquals(new Position(1, 1), game.getHero().getPosition());
        assertEquals(Rules.maxHealth(), game.getHero().getHealth());
        assertEquals(0, game.getHero().getKeys());
        assertEquals(0, game.getHero().getGold());
        assertEquals(0, game.getTurn());
        assertEquals(0, game.getDefeatedMonsters());
        assertEquals(4, game.getMonsters().size());
        assertEquals(GameStatus.RUNNING, game.getStatus());
    }

    @Test
    void wallAndWaitBothConsumeATurnAndLetMonstersAct() {
        Game game = game("""
                ######
                #H.f.#
                ######
                """);
        game.move(Direction.UP);
        assertEquals(new Position(1, 1), game.getHero().getPosition());
        assertEquals(new Position(2, 1), game.getMonsters().get(0).getPosition());
        assertEquals(1, game.getTurn());
        game.waitTurn();
        assertEquals(Rules.maxHealth() - Rules.attackDamage(), game.getHero().getHealth());
        assertEquals(2, game.getTurn());
    }

    @Test
    void boundaryWithoutWallsIsStillSafe() {
        Game game = game("H.");
        game.move(Direction.LEFT);
        game.move(Direction.UP);
        assertEquals(new Position(0, 0), game.getHero().getPosition());
        assertEquals(2, game.getTurn());
    }

    @Test
    void keyAndGoldAreCollectedOnlyOnce() {
        Game game = game("######\n#HKG.#\n######");
        game.move(Direction.RIGHT);
        assertEquals(1, game.getHero().getKeys());
        assertNull(game.getItem(new Position(2, 1)));
        game.move(Direction.RIGHT);
        assertEquals(Rules.goldValue(), game.getHero().getGold());
        assertNull(game.getItem(new Position(3, 1)));
        game.move(Direction.LEFT);
        game.move(Direction.RIGHT);
        assertEquals(1, game.getHero().getKeys());
        assertEquals(Rules.goldValue(), game.getHero().getGold());
    }

    @Test
    void potionHealsOneLifeButNeverExceedsMaximumAndIsConsumed() {
        Game game = game("#######\n#HPP..#\n#######");
        game.getHero().hurt();
        game.move(Direction.RIGHT);
        assertEquals(Rules.maxHealth(), game.getHero().getHealth());
        game.move(Direction.RIGHT);
        assertEquals(Rules.maxHealth(), game.getHero().getHealth());
        assertNull(game.getItem(new Position(2, 1)));
        assertNull(game.getItem(new Position(3, 1)));
    }

    @Test
    void doorBlocksWithoutKeyAndOpensPermanentlyWithOneKey() {
        Game game = game("#######\n#KHDE.#\n#######");
        Position door = new Position(3, 1);
        game.move(Direction.RIGHT);
        assertEquals(new Position(2, 1), game.getHero().getPosition());
        assertEquals('D', game.getTile(door).getSymbol());
        assertEquals(1, game.getTurn());
        game.move(Direction.LEFT);
        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        assertEquals(door, game.getHero().getPosition());
        assertEquals(0, game.getHero().getKeys());
        assertEquals('/', game.getTile(door).getSymbol());
        game.move(Direction.LEFT);
        game.move(Direction.RIGHT);
        assertEquals(door, game.getHero().getPosition());
    }

    @Test
    void goblinDiesBeforeItsTurnAndHeroStaysInPlace() {
        Game game = game("#####\n#Hg.#\n#####");
        game.move(Direction.RIGHT);
        assertTrue(game.getMonsters().isEmpty());
        assertEquals(1, game.getDefeatedMonsters());
        assertEquals(new Position(1, 1), game.getHero().getPosition());
        assertEquals(Rules.maxHealth(), game.getHero().getHealth());
        game.move(Direction.RIGHT);
        assertEquals(new Position(2, 1), game.getHero().getPosition());
    }

    @Test
    void ghostRequiresTwoHitsAndCanRetaliateAfterTheFirst() {
        Game game = game("#####\n#Hf.#\n#####");
        game.move(Direction.RIGHT);
        assertEquals(Rules.ghostHealth() - Rules.attackDamage(), game.getMonsters().get(0).getHealth());
        assertEquals(Rules.maxHealth() - Rules.attackDamage(), game.getHero().getHealth());
        game.move(Direction.RIGHT);
        assertTrue(game.getMonsters().isEmpty());
        assertEquals(1, game.getDefeatedMonsters());
        assertEquals(new Position(1, 1), game.getHero().getPosition());
    }

    @Test
    void ghostChoosesClosestNeighborAndBreaksTiesUpRightDownLeft() {
        Game game = game("""
                #######
                #...H.#
                #.....#
                #..f..#
                #######
                """);
        game.waitTurn();
        assertEquals(new Position(3, 2), game.getMonsters().get(0).getPosition());
    }

    @Test
    void ghostDoesNotTakeADetourThatWouldIncreaseDistance() {
        Game game = game("""
                #######
                #H#f..#
                #######
                """);
        game.waitTurn();
        assertEquals(new Position(3, 1), game.getMonsters().get(0).getPosition());
    }

    @Test
    void goblinUsesRandomChoiceAmongAvailableNeighbors() {
        Position[] expected = {
                new Position(3, 1), new Position(4, 2), new Position(3, 3), new Position(2, 2)
        };
        for (int choice = 0; choice < expected.length; choice++) {
            int selected = choice;
            Random random = new Random(0) {
                @Override public int nextInt(int bound) {
                    assertEquals(Direction.values().length, bound);
                    return selected;
                }
            };
            Game game = new Game("#######\n#H....#\n#..g..#\n#.....#\n#######", random);
            game.waitTurn();
            assertEquals(expected[choice], game.getMonsters().get(0).getPosition());
        }
    }

    @Test
    void monstersCannotUseWallsDoorsExitsOrOccupiedSquares() {
        Game game = game("""
                #########
                #H#DgEf##
                #########
                """);
        List<Position> before = game.getMonsters().stream().map(Monster::getPosition).toList();
        game.waitTurn();
        assertEquals(before, game.getMonsters().stream().map(Monster::getPosition).toList());
        Game neighbors = game("#######\n#H#gg##\n#######");
        before = neighbors.getMonsters().stream().map(Monster::getPosition).toList();
        neighbors.waitTurn();
        assertEquals(before, neighbors.getMonsters().stream().map(Monster::getPosition).toList());
    }

    @Test
    void openedDoorIsStillForbiddenToMonstersAndProtectsHero() {
        Game game = game("######\n#HKDf#\n######");
        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        assertEquals(new Position(3, 1), game.getHero().getPosition());
        int health = game.getHero().getHealth();
        game.waitTurn();
        assertEquals(health, game.getHero().getHealth());
        assertEquals(new Position(4, 1), game.getMonsters().get(0).getPosition());
    }

    @Test
    void monsterWalksOverItemWithoutCollectingIt() {
        Game game = game("#######\n#H.Gf.#\n#######");
        game.waitTurn();
        assertEquals(new Position(3, 1), game.getMonsters().get(0).getPosition());
        assertEquals('G', game.getItem(new Position(3, 1)).getSymbol());
        assertEquals(0, game.getHero().getGold());
    }

    @Test
    void monstersActSequentiallyAndNeverOverlap() {
        Game game = game("#######\n#H.ff.#\n#######");
        game.waitTurn();
        assertEquals(new Position(2, 1), game.getMonsters().get(0).getPosition());
        assertEquals(new Position(3, 1), game.getMonsters().get(1).getPosition());
    }

    @Test
    void winImmediatelyFreezesAllSubsequentActions() {
        Game game = game("######\n#HE.f#\n######");
        Position monster = game.getMonsters().get(0).getPosition();
        game.move(Direction.RIGHT);
        assertEquals(GameStatus.WON, game.getStatus());
        assertEquals(monster, game.getMonsters().get(0).getPosition());
        assertFrozen(game);
    }

    @Test
    void deathStopsTheTurnImmediatelyAndHealthNeverBecomesNegative() {
        Game game = game("#####\n#fHf#\n#####");
        game.waitTurn();
        game.waitTurn();
        assertEquals(GameStatus.LOST, game.getStatus());
        assertEquals(0, game.getHero().getHealth());
        assertFrozen(game);
    }

    @Test
    void restartRestoresItemsDoorHeroMonstersAndCounters() {
        Game game = game("#########\n#HKGDgfE#\n#########");
        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        game.move(Direction.RIGHT);
        game.restart();
        assertEquals(0, game.getTurn());
        assertEquals(0, game.getDefeatedMonsters());
        assertEquals(Rules.maxHealth(), game.getHero().getHealth());
        assertEquals(0, game.getHero().getGold());
        assertEquals(0, game.getHero().getKeys());
        assertEquals(new Position(1, 1), game.getHero().getPosition());
        assertEquals('D', game.getTile(new Position(4, 1)).getSymbol());
        assertNotNull(game.getItem(new Position(2, 1)));
        assertNotNull(game.getItem(new Position(3, 1)));
        assertEquals(2, game.getMonsters().size());
        assertEquals(GameStatus.RUNNING, game.getStatus());
    }

    @Test
    void restartAlsoWorksAfterWinningOrLosing() {
        Game won = game("HE");
        won.move(Direction.RIGHT);
        won.restart();
        assertEquals(GameStatus.RUNNING, won.getStatus());
        Game lost = game("#####\n#Hf##\n#####");
        for (int turn = 0; turn < Rules.maxHealth(); turn++) lost.waitTurn();
        assertEquals(GameStatus.LOST, lost.getStatus());
        lost.restart();
        assertEquals(GameStatus.RUNNING, lost.getStatus());
        assertEquals(Rules.maxHealth(), lost.getHero().getHealth());
    }

    @Test
    void malformedLevelsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> game(""));
        assertThrows(IllegalArgumentException.class, () -> game("###\n#H"));
        assertThrows(IllegalArgumentException.class, () -> game("..."));
        assertThrows(IllegalArgumentException.class, () -> game("HH"));
        assertThrows(IllegalArgumentException.class, () -> game("H?"));
    }

    @Test
    void monsterCollectionCannotBeMutatedExternally() {
        Game game = new Game();
        assertThrows(UnsupportedOperationException.class, () -> game.getMonsters().clear());
    }

    @Test
    void allDeclaredModelFieldsArePrivateAndStaticsAreFinal() {
        List<Class<?>> classes = List.of(Rules.class, Position.class, Direction.class,
                GameStatus.class, Hero.class, Tile.class, Floor.class, Wall.class, Door.class,
                Exit.class, Item.class, Key.class, Gold.class, Potion.class, Monster.class,
                Goblin.class, Ghost.class, Level.class, Game.class);
        for (Class<?> type : classes) {
            for (var field : type.getDeclaredFields()) {
                if (field.isSynthetic() || field.isEnumConstant()) continue;
                assertTrue(Modifier.isPrivate(field.getModifiers()), type + ": " + field.getName());
                if (Modifier.isStatic(field.getModifiers())) {
                    assertTrue(Modifier.isFinal(field.getModifiers()), type + ": " + field.getName());
                }
                assertFalse(field.getType().getName().startsWith("javafx."));
            }
        }
    }

    @Test
    void providedLevelCanActuallyBeCompleted() {
        Game game = game(Level.defaultLayout());
        followRoute(game, findSymbol(game, 'K'));
        assertEquals(1, game.getHero().getKeys());
        Position door = findSymbol(game, 'D');
        followRoute(game, door);
        assertEquals('/', game.getTile(door).getSymbol());
        assertEquals(0, game.getHero().getKeys());
        followRoute(game, findSymbol(game, 'E'));
        assertEquals(GameStatus.WON, game.getStatus());
    }

    @Test
    void randomPlayPreservesOccupancyAndHealthInvariants() {
        for (int seed = 0; seed < 30; seed++) {
            Game game = new Game(Level.defaultLayout(), new Random(seed));
            Random actions = new Random(seed);
            for (int turn = 0; turn < 300; turn++) {
                game.move(Direction.values()[actions.nextInt(Direction.values().length)]);
                assertTrue(game.getHero().getHealth() >= 0);
                assertTrue(game.getHero().getHealth() <= Rules.maxHealth());
                assertNotEquals('#', game.getTile(game.getHero().getPosition()).getSymbol());
                assertNotEquals('D', game.getTile(game.getHero().getPosition()).getSymbol());
                Set<Position> occupied = new HashSet<>();
                for (Monster monster : game.getMonsters()) {
                    assertTrue(occupied.add(monster.getPosition()));
                    assertTrue(game.getTile(monster.getPosition()).allowsMonster());
                    assertNotEquals(game.getHero().getPosition(), monster.getPosition());
                }
            }
        }
    }

    private void assertFrozen(Game game) {
        int turn = game.getTurn();
        int health = game.getHero().getHealth();
        Position hero = game.getHero().getPosition();
        List<Position> monsters = game.getMonsters().stream().map(Monster::getPosition).toList();
        for (Direction direction : Direction.values()) game.move(direction);
        game.waitTurn();
        assertEquals(turn, game.getTurn());
        assertEquals(health, game.getHero().getHealth());
        assertEquals(hero, game.getHero().getPosition());
        assertEquals(monsters, game.getMonsters().stream().map(Monster::getPosition).toList());
    }

    private Position findSymbol(Game game, char symbol) {
        for (int row = 0; row < game.getHeight(); row++) {
            for (int column = 0; column < game.getWidth(); column++) {
                Position position = new Position(column, row);
                Item item = game.getItem(position);
                if (game.getTile(position).getSymbol() == symbol
                        || item != null && item.getSymbol() == symbol) return position;
            }
        }
        throw new AssertionError("Missing symbol: " + symbol);
    }

    private void followRoute(Game game, Position target) {
        Queue<Position> pending = new ArrayDeque<>();
        Map<Position, Position> parents = new HashMap<>();
        Position start = game.getHero().getPosition();
        pending.add(start);
        parents.put(start, start);
        while (!pending.isEmpty() && !parents.containsKey(target)) {
            Position current = pending.remove();
            for (Direction direction : Direction.values()) {
                Position next = current.neighbor(direction);
                if (next.column() < 0 || next.column() >= game.getWidth()
                        || next.row() < 0 || next.row() >= game.getHeight()) continue;
                char symbol = game.getTile(next).getSymbol();
                if (symbol == '#' || symbol == 'D' && game.getHero().getKeys() == 0
                        || parents.containsKey(next)) continue;
                parents.put(next, current);
                pending.add(next);
            }
        }
        assertTrue(parents.containsKey(target), "Target must be reachable: " + target);
        List<Position> route = new ArrayList<>();
        for (Position step = target; !step.equals(start); step = parents.get(step)) route.add(0, step);
        for (Position step : route) {
            int attempts = 0;
            while (!game.getHero().getPosition().equals(step) && attempts++ < 10) {
                assertEquals(GameStatus.RUNNING, game.getStatus(), "Premature end at " + step);
                Position current = game.getHero().getPosition();
                Direction direction = List.of(Direction.values()).stream()
                        .filter(value -> current.neighbor(value).equals(step)).findFirst().orElseThrow();
                game.move(direction);
            }
            assertEquals(step, game.getHero().getPosition());
        }
    }
}
