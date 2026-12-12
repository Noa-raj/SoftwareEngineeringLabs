package il.cshaifasweng.OCSFMediatorExample.server;

public class App {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 3000 : Integer.parseInt(args[0]);
        SimpleServer server = new SimpleServer(port);
        server.listen();
        System.out.println("Server is listening on port " + port);
    }
}
