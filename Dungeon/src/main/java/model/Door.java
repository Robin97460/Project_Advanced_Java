package model;

public final class Door extends Tile {
    private boolean open;

    @Override public char getSymbol() { return open ? '/' : 'D'; }

    @Override boolean enter(Hero hero) {
        if (!open) {
            open = hero.spendKey();
        }
        return open;
    }
}
