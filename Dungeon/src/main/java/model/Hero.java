package model;

public final class Hero {
    private Position position;
    private int health = Rules.maxHealth();
    private int keys;
    private int gold;

    Hero(Position position) { this.position = position; }

    public Position getPosition() { return position; }
    public int getHealth() { return health; }
    public int getKeys() { return keys; }
    public int getGold() { return gold; }

    void moveTo(Position destination) { position = destination; }
    void hurt() { health = Math.max(0, health - Rules.attackDamage()); }
    void heal() { health = Math.min(Rules.maxHealth(), health + Rules.potionHealing()); }
    void addKey() { keys++; }
    void addGold() { gold += Rules.goldValue(); }

    boolean spendKey() {
        if (keys == 0) {
            return false;
        }
        keys--;
        return true;
    }
}
