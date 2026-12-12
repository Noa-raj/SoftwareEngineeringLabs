package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import ocsf.client.AbstractClient;
import org.greenrobot.eventbus.EventBus;

public class SimpleClient extends AbstractClient {
    public SimpleClient(String host, int port) {
        super(host, port);
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof GameState) {
            EventBus.getDefault().post(new GameEvent(this, (GameState) msg, null));
        }
    }

    @Override
    protected void connectionClosed() {
        EventBus.getDefault().post(new GameEvent(this, null, "Disconnected"));
    }

    @Override
    protected void connectionException(Exception e) {
        EventBus.getDefault().post(new GameEvent(this, null, "Connection lost"));
    }
}
