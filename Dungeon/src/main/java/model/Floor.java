package model;

public final class Floor extends Tile {
    @Override public char getSymbol() { return '.'; }
    @Override boolean enter(Hero hero) { return true; }
    @Override boolean allowsMonster() { return true; }
}
