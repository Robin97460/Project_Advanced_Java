package model;

public enum GameStatus {
    RUNNING("Trouvez la sortie verte."),
    WON("Victoire ! Vous avez quitt\u00e9 le donjon."),
    LOST("D\u00e9faite ! Le donjon a eu raison de vous.");

    private final String message;

    GameStatus(String message) { this.message = message; }

    public String getMessage() { return message; }
}
