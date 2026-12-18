package model;

public final class Key extends Item {
    @Override public char getSymbol() { return 'K'; }
    @Override void collect(Hero hero) { hero.addKey(); }
}
