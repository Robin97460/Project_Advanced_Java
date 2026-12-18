package model;

/** Values fixed by the assignment, shared by the model and the display. */
public final class Rules {
    private static final int COLUMNS = 25;
    private static final int ROWS = 15;
    private static final int MAX_HEALTH = 3;
    private static final int GOLD_VALUE = 10;
    private static final int GOBLIN_HEALTH = 1;
    private static final int GHOST_HEALTH = 2;
    private static final int ATTACK_DAMAGE = 1;
    private static final int POTION_HEALING = 1;

    private Rules() { }

    public static int columns() { return COLUMNS; }
    public static int rows() { return ROWS; }
    public static int maxHealth() { return MAX_HEALTH; }
    public static int goldValue() { return GOLD_VALUE; }
    public static int goblinHealth() { return GOBLIN_HEALTH; }
    public static int ghostHealth() { return GHOST_HEALTH; }
    static int attackDamage() { return ATTACK_DAMAGE; }
    static int potionHealing() { return POTION_HEALING; }
}
