package model;

public final class Potion extends Item {
    @Override public char getSymbol() { return 'P'; }
    @Override void collect(Hero hero) { hero.heal(); }
}
