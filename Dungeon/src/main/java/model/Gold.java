package model;

public final class Gold extends Item {
    @Override public char getSymbol() { return 'G'; }
    @Override void collect(Hero hero) { hero.addGold(); }
}
