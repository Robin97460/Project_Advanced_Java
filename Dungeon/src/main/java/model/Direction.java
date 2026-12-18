package model;

/** Declaration order is also the ghost's tie-breaking order. */
public enum Direction {
    UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

    private final int columnDelta;
    private final int rowDelta;

    Direction(int columnDelta, int rowDelta) {
        this.columnDelta = columnDelta;
        this.rowDelta = rowDelta;
    }

    public int columnDelta() { return columnDelta; }
    public int rowDelta() { return rowDelta; }
}
