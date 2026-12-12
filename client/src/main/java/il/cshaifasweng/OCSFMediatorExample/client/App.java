package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.io.IOException;

public class App extends Application {
    private final TextField host = new TextField("localhost");
    private final TextField port = new TextField("3000");
    private final Button connect = new Button("Connect");
    private final Button disconnect = new Button("Disconnect");
    private final Label symbol = new Label("Your symbol: -");
    private final Label status = new Label("Connect to the server to start");
    private final Button[] cells = new Button[9];
    private SimpleClient client;
    private boolean connecting;
    private boolean stopped;

    @Override
    public void start(Stage stage) {
        EventBus.getDefault().register(this);
        host.setPrefWidth(145);
        port.setPrefWidth(75);
        HBox connection = new HBox(8, new Label("Host:"), host, new Label("Port:"), port);
        connection.setAlignment(Pos.CENTER);
        HBox actions = new HBox(8, connect, disconnect);
        actions.setAlignment(Pos.CENTER);
        connect.setOnAction(e -> connectToServer());
        disconnect.setOnAction(e -> disconnectFromServer());
        disconnect.setDisable(true);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);
        for (int i = 0; i < cells.length; i++) {
            final int cell = i;
            cells[i] = new Button("");
            cells[i].setMinSize(85, 85);
            cells[i].setStyle("-fx-font-size: 30px;");
            cells[i].setDisable(true);
            cells[i].setOnAction(e -> play(cell));
            grid.add(cells[i], i % 3, i / 3);
        }
        Label title = new Label("Tic Tac Toe");
        title.setStyle("-fx-font-size: 23px; -fx-font-weight: bold;");
        status.setWrapText(true);
        VBox layout = new VBox(12, title, connection, actions, symbol, grid, status);
        layout.setPadding(new Insets(18));
        layout.setAlignment(Pos.CENTER);
        stage.setTitle("Lab 7 - Tic Tac Toe");
        stage.setScene(new Scene(layout, 420, 470));
        stage.show();
    }

    private void connectToServer() {
        int portNumber;
        try {
            portNumber = Integer.parseInt(port.getText().trim());
            if (portNumber < 1 || portNumber > 65535 || host.getText().trim().isEmpty()) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            status.setText("Enter a valid host and port.");
            return;
        }
        SimpleClient newClient = new SimpleClient(host.getText().trim(), portNumber);
        client = newClient;
        connecting = true;
        setConnectionControls(true);
        status.setText("Connecting...");
        // A connection can take time, so do not block the JavaFX thread.
        Thread thread = new Thread(() -> {
            try {
                newClient.openConnection();
                Platform.runLater(() -> {
                    if (stopped || client != newClient) {
                        try { newClient.closeConnection(); } catch (IOException ignored) { }
                        return;
                    }
                    connecting = false;
                    disconnect.setDisable(false);
                });
            } catch (IOException e) {
                EventBus.getDefault().post(new GameEvent(newClient, null, "Could not connect: " + e.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void setConnectionControls(boolean active) {
        connect.setDisable(active);
        host.setDisable(active);
        port.setDisable(active);
        disconnect.setDisable(!active || connecting);
    }

    private void play(int cell) {
        if (client == null) return;
        disableBoard();
        try {
            client.sendToServer(new Move(cell));
        } catch (IOException e) {
            disconnectFromServer();
            status.setText("Could not send move.");
        }
    }

    // EventBus receives updates on the network thread; JavaFX updates run on its own thread.
    @Subscribe
    public void onGameEvent(GameEvent event) {
        Platform.runLater(() -> {
            if (stopped || event.source != client) return;
            if (event.state == null) {
                client = null;
                connecting = false;
                setConnectionControls(false);
                clearBoard();
                status.setText(event.error);
            } else showGame(event.state);
        });
    }

    private void showGame(GameState state) {
        symbol.setText("Your symbol: " + (state.symbol == ' ' ? "-" : state.symbol));
        status.setText(state.message);
        boolean myTurn = state.status.equals("PLAYING") && state.symbol == state.turn;
        for (int i = 0; i < cells.length; i++) {
            char value = state.board.charAt(i);
            cells[i].setText(value == ' ' ? "" : String.valueOf(value));
            cells[i].setDisable(!myTurn || value != ' ');
        }
    }

    private void disableBoard() {
        for (Button cell : cells) cell.setDisable(true);
    }

    private void clearBoard() {
        for (Button cell : cells) cell.setText("");
        symbol.setText("Your symbol: -");
        disableBoard();
    }

    private void disconnectFromServer() {
        SimpleClient old = client;
        client = null;
        connecting = false;
        if (old != null) {
            try { old.closeConnection(); } catch (IOException ignored) { }
        }
        setConnectionControls(false);
        clearBoard();
        status.setText("Disconnected");
    }

    @Override
    public void stop() {
        stopped = true;
        EventBus.getDefault().unregister(this);
        disconnectFromServer();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
