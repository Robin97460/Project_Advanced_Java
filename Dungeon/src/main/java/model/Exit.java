package model;

public final class Exit extends Tile {
    @Override public char getSymbol() { return 'E'; }
    @Override boolean enter(Hero hero) { return true; }
    @Override void onArrival(Game game) { game.win(); }
}
