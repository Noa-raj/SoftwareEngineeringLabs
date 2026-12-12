package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.Random;

public class SimpleServer extends AbstractServer {
    private ConnectionToClient player1, player2;
    private final Queue<ConnectionToClient> waitingClients = new ArrayDeque<>();
    private char symbol1 = ' ', symbol2 = ' ', turn = ' ';
    private final char[] board = new char[9];
    private final Random random = new Random();
    private String status = "WAITING";
    private char winner = ' ';

    public SimpleServer(int port) {
        super(port);
        Arrays.fill(board, ' ');
    }

    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        waitingClients.add(client);
        System.out.println("Player connected: " + client.getInetAddress());
        if (status.equals("WAITING")) startNextGame();
        updateWaitingClients();
    }

    @Override
    protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (client != player1 && client != player2) return;
        if (!(msg instanceof Move)) return;
        char symbol = client == player1 ? symbol1 : symbol2;
        int cell = ((Move) msg).cell;
        // Only the server decides whether a move is legal.
        if (!status.equals("PLAYING") || symbol != turn || cell < 0 || cell >= 9 || board[cell] != ' ') {
            send(client, symbol, status, "Invalid move. " + messageFor(symbol));
            return;
        }
        board[cell] = symbol;
        System.out.println(symbol + " played cell " + cell);
        if (hasWon(symbol)) {
            winner = symbol;
            status = "WIN";
            turn = ' ';
        } else if (isFull()) {
            status = "DRAW";
            turn = ' ';
        } else turn = turn == 'X' ? 'O' : 'X';
        updatePlayers();
    }

    private boolean hasWon(char symbol) {
        int[][] lines = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
        for (int[] line : lines) {
            if (board[line[0]] == symbol && board[line[1]] == symbol && board[line[2]] == symbol) return true;
        }
        return false;
    }

    private boolean isFull() {
        for (char cell : board) if (cell == ' ') return false;
        return true;
    }

    private String messageFor(char symbol) {
        switch (status) {
            case "WAITING": return "Waiting for another player...";
            case "PLAYING": return turn == symbol ? "Your turn" : "Opponent's turn";
            case "WIN": return winner == symbol ? "You won!" : "You lost!";
            case "DRAW": return "Draw!";
            default: return "";
        }
    }

    private void updatePlayers() {
        if (player1 != null) send(player1, symbol1, status, messageFor(symbol1));
        if (player2 != null) send(player2, symbol2, status, messageFor(symbol2));
    }

    private void updateWaitingClients() {
        int position = 1;
        for (ConnectionToClient client : waitingClients) {
            send(client, new GameState("         ", ' ', ' ', "WAITING",
                    "Waiting for a game. Queue position: " + position++));
        }
    }

    private void startNextGame() {
        if (player1 == null) player1 = waitingClients.poll();
        if (player2 == null) player2 = waitingClients.poll();
        if (player1 != null && player2 != null) {
            Arrays.fill(board, ' ');
            symbol1 = random.nextBoolean() ? 'X' : 'O';
            symbol2 = symbol1 == 'X' ? 'O' : 'X';
            turn = random.nextBoolean() ? 'X' : 'O';
            winner = ' ';
            status = "PLAYING";
            System.out.println("Game started. First turn: " + turn);
        } else {
            Arrays.fill(board, ' ');
            symbol1 = symbol2 = turn = winner = ' ';
            status = "WAITING";
        }
        updatePlayers();
    }

    private void send(ConnectionToClient client, char symbol, String state, String text) {
        send(client, new GameState(new String(board), symbol, turn, state, text));
    }

    private void send(ConnectionToClient client, GameState state) {
        try {
            client.sendToClient(state);
        } catch (IOException e) {
            System.out.println("Could not send update: " + e.getMessage());
        }
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        removePlayer(client);
    }

    @Override
    protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
        removePlayer(client);
    }

    private void removePlayer(ConnectionToClient client) {
        if (waitingClients.remove(client)) {
            System.out.println("Waiting client disconnected");
            updateWaitingClients();
            return;
        }
        if (client == player1) {
            player1 = player2;
            player2 = null;
        } else if (client == player2) player2 = null;
        else return;
        Arrays.fill(board, ' ');
        symbol1 = symbol2 = turn = winner = ' ';
        status = "WAITING";
        System.out.println("Player disconnected");
        startNextGame();
        updateWaitingClients();
    }
}
