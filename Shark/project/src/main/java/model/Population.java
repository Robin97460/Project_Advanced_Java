package model;

public record Population(long turn, int tuna, int sharks, int empty) {
    public Population plus(Population other) {
        return new Population(turn, tuna + other.tuna, sharks + other.sharks, empty + other.empty);
    }
}
