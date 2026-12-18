package model;

public final class Wall extends Tile {
    @Override public char getSymbol() { return '#'; }
    @Override boolean enter(Hero hero) { return false; }
}
