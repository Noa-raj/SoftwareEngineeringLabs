# Lab 6: OCSF SimpleChat

The original SimpleChat and OCSF Java sources were extracted from the supplied
`ocsf.zip` into `src\main\java`. The existing Lab 3 project remains separate.

## Build the executable JARs

From the repository root, run:

```powershell
.\mvnw.cmd -f lab6\pom.xml clean package
```

The build creates two JARs under `lab6\target`:

- `software-engineering-labs-lab6-1.0-SNAPSHOT.jar` — server
- `software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar` — client

Both use the JDK only; the OCSF classes are included in each JAR.

## Run on one computer

Open two terminals in the repository root. Start the server in the first:

```powershell
java -jar lab6\target\software-engineering-labs-lab6-1.0-SNAPSHOT.jar 31001
```

After it prints `Server listening for connections on port 31001`, start the
client in the second:

```powershell
java -jar lab6\target\software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar localhost 31001
```

Type a chat message to see the server echo it to connected clients. Type `send`
to enter last name, ID number, and address; those fields are sent
as one OCSF object to the server. The server acknowledges the request without
logging or broadcasting the values. Type `quit` to disconnect a client; use
Ctrl+C in the server terminal to stop the server.

Both programs default to the original port `3000` when no port is supplied.
These examples explicitly use `31001` because port `3000` may already be in
use. If `31001` is also in use, choose another available port and pass the
same port to both programs.

## Run on two computers

1. Build on this computer and copy the server JAR to the server computer and
   the client JAR to the client computer. Install a compatible JDK on both.
2. Connect the computers to the same trusted local network. The provided
   networking handout recommends using a phone hotspot if the campus Wi-Fi
   blocks peer-to-peer connections.
3. On the server computer, allow inbound TCP port 31001 through the firewall
   for the trusted private network, then start the server JAR on port 31001.
4. On the server computer, run `ipconfig` and find its IPv4 address on the
   shared network. On the client computer, run the client JAR with that address
   and port 31001, for example:

   ```powershell
   java -jar software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar 192.168.1.20 31001
   ```

   Replace the example address with the server computer's actual address.

If using ngrok as described in the supplied handout, use only synthetic test
details: OCSF traffic is not encrypted, and ngrok exposes the forwarded server
port to the internet. Do not send a real ID number or home address through an
untrusted network or ngrok tunnel.

## Manual submission evidence

Capture screenshots of the local server and client exchanging a message, the
client sending the `send` command and the server acknowledging it, and the
client/server running on two different computers. The two-computer screenshot
and physical network setup must be completed manually.
