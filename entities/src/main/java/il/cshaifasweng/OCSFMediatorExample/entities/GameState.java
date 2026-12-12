package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

// A snapshot of the game, sent from the server to one player.
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String board;
    public final char symbol;
    public final char turn;
    public final String status;
    public final String message;

    public GameState(String board, char symbol, char turn, String status, String message) {
        this.board = board;
        this.symbol = symbol;
        this.turn = turn;
        this.status = status;
        this.message = message;
    }
}
