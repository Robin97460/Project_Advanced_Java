package model;

public record Position(int column, int row) {
    public Position neighbor(Direction direction) {
        return new Position(column + direction.columnDelta(), row + direction.rowDelta());
    }

    public int distanceTo(Position other) {
        return Math.abs(column - other.column) + Math.abs(row - other.row);
    }
}
