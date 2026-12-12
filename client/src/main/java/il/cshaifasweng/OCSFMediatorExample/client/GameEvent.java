package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;

public class GameEvent {
    public final SimpleClient source;
    public final GameState state;
    public final String error;

    public GameEvent(SimpleClient source, GameState state, String error) {
        this.source = source;
        this.state = state;
        this.error = error;
    }
}
