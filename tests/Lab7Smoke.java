import il.cshaifasweng.OCSFMediatorExample.server.SimpleServer;
import il.cshaifasweng.OCSFMediatorExample.entities.*;
import ocsf.client.AbstractClient;
import java.util.concurrent.*;
import java.net.ServerSocket;

public class Lab7Smoke {
    static class Client extends AbstractClient {
        BlockingQueue<GameState> updates = new LinkedBlockingQueue<>();
        Client(int port) { super("127.0.0.1", port); }
        protected void handleMessageFromServer(Object message) { updates.add((GameState)message); }
        GameState next() throws Exception {
            GameState s = updates.poll(4, TimeUnit.SECONDS);
            if (s == null) throw new AssertionError("No server update");
            return s;
        }
    }
    static void check(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static GameState nextWithStatus(Client client, String status) throws Exception {
        for (int i = 0; i < 5; i++) {
            GameState state = client.next();
            if (state.status.equals(status)) return state;
        }
        throw new AssertionError("Did not receive status " + status);
    }

    static GameState[] move(Client a, Client b, Client active, int cell) throws Exception {
        active.sendToServer(new Move(cell));
        GameState sa = a.next(), sb = b.next();
        check(sa.board.equals(sb.board), "Boards differ");
        check(sa.turn == sb.turn && sa.status.equals(sb.status), "State differs");
        return new GameState[]{sa,sb};
    }
    static void runGame(boolean draw) throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) { port = socket.getLocalPort(); }
        SimpleServer s = new SimpleServer(port);
        s.listen();
        Client a = new Client(port), b = new Client(port);
        try {
            a.openConnection();
            GameState waiting = a.next();
            check(waiting.status.equals("WAITING") && waiting.symbol == ' ', "Waiting state");
            b.openConnection();
            GameState sa = a.next(), sb = b.next();
            check(sa.status.equals("PLAYING") && sb.status.equals("PLAYING"), "Start state");
            check(sa.symbol != sb.symbol && (sa.symbol == 'X' || sa.symbol == 'O'), "Symbols");
            Client first = sa.symbol == sa.turn ? a : b, second = first == a ? b : a;
            second.sendToServer(new Move(0));
            check(second.next().message.startsWith("Invalid move"), "Wrong turn");
            first.sendToServer(new Move(-1));
            check(first.next().message.startsWith("Invalid move"), "Invalid index");
            int[] sequence = draw ? new int[]{0,1,2,4,3,5,7,6,8} : new int[]{0,3,1,4,2};
            GameState[] states = null;
            for (int i=0; i<sequence.length; i++) {
                Client active = i % 2 == 0 ? first : second;
                states = move(a,b,active,sequence[i]);
                if (i == 0) {
                    second.sendToServer(new Move(0));
                    check(second.next().message.startsWith("Invalid move"), "Occupied square");
                }
            }
            check(states[0].status.equals(draw ? "DRAW" : "WIN"), "End result");
            if (!draw) check((states[0].message.equals("You won!") && states[1].message.equals("You lost!")) || (states[1].message.equals("You won!") && states[0].message.equals("You lost!")), "Win notifications");
            first.sendToServer(new Move(8));
            check(first.next().message.startsWith("Invalid move"), "Move after finish");
            b.closeConnection();
            check(a.next().status.equals("WAITING"), "Disconnect state");
            Client replacement = new Client(port);
            try {
                replacement.openConnection();
                check(a.next().status.equals("PLAYING") && replacement.next().board.equals("         "), "Restart after disconnect");
            } finally { replacement.closeConnection(); }
        } finally { a.closeConnection(); b.closeConnection(); s.close(); }
    }

    static void runQueue() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) { port = socket.getLocalPort(); }
        SimpleServer s = new SimpleServer(port);
        s.listen();
        Client a = new Client(port), b = new Client(port), c = new Client(port), d = new Client(port), e = new Client(port);
        try {
            a.openConnection();
            check(a.next().status.equals("WAITING"), "First player waits");
            b.openConnection();
            GameState aStarted = nextWithStatus(a, "PLAYING");
            GameState bStarted = b.next();
            check(aStarted.status.equals("PLAYING") && bStarted.status.equals("PLAYING"), "First game starts");
            Client first = aStarted.symbol == aStarted.turn ? a : b;
            first.sendToServer(new Move(0));
            check(a.next().board.charAt(0) != ' ' && b.next().board.charAt(0) != ' ', "Active game records a move");

            c.openConnection();
            GameState cWaiting = c.next();
            check(cWaiting.status.equals("WAITING") && cWaiting.message.endsWith("1") && cWaiting.board.equals("         "), "Third client joins queue without seeing active board");
            d.openConnection();
            GameState dWaiting = d.next();
            check(dWaiting.status.equals("WAITING") && dWaiting.message.endsWith("2") && dWaiting.board.equals("         "), "Fourth client follows FIFO order without seeing active board");

            c.closeConnection();
            check(d.next().message.endsWith("1"), "Queue position updates after waiting client disconnects");
            b.closeConnection();
            GameState aRestarted = nextWithStatus(a, "PLAYING");
            GameState dStarted = nextWithStatus(d, "PLAYING");
            check(aRestarted.board.equals("         ") && dStarted.board.equals("         "), "Queued client replaces disconnected player in a fresh game");
            check(aRestarted.symbol != dStarted.symbol, "Replacement game assigns opposite symbols");

            a.closeConnection();
            check(nextWithStatus(d, "WAITING").message.equals("Waiting for another player..."), "Remaining player waits after disconnect");
            e.openConnection();
            check(nextWithStatus(d, "PLAYING").board.equals("         "), "Next client starts a fresh game with waiting player");
            check(e.next().status.equals("PLAYING"), "New client is paired");
        } finally {
            a.closeConnection();
            b.closeConnection();
            c.closeConnection();
            d.closeConnection();
            e.closeConnection();
            s.close();
        }
    }

    public static void main(String[] args) throws Exception {
        runGame(false); runGame(true); runQueue();
        System.out.println("PASS: game rules, win, draw, disconnect/reconnect, FIFO waiting queue, queued-client removal, and replacement matchmaking.");
    }
}
