package model;

public abstract class Tile {
    public abstract char getSymbol();
    abstract boolean enter(Hero hero);

    boolean allowsMonster() { return false; }
    void onArrival(Game game) { }
}
