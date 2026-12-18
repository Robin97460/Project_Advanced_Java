package model;

public final class Rules {
    private static final int TUNA_BREEDING = 3;
    private static final int SHARK_BREEDING = 10;
    private static final int STARVATION = 3;
    private static final double INITIAL_TUNA = 0.30;
    private static final double INITIAL_SHARKS = 0.03;
    private static final int HISTORY_LENGTH = 300;

    private Rules() { }

    public static int tunaBreeding() { return TUNA_BREEDING; }
    public static int sharkBreeding() { return SHARK_BREEDING; }
    public static int starvation() { return STARVATION; }
    public static double initialTuna() { return INITIAL_TUNA; }
    public static double initialSharks() { return INITIAL_SHARKS; }
    public static int historyLength() { return HISTORY_LENGTH; }
}
