# Lab 6: OCSF SimpleChat

The original SimpleChat and OCSF Java sources were extracted from the supplied
`ocsf.zip`. The OCSF framework classes and `ChatIF` are unchanged.

## Build the executable JARs

Use JDK 21 or newer. From this `lab6` directory, with Maven installed, run:

```powershell
mvn clean package
```

If `lab6` is inside the original repository that contains the Maven wrapper,
you may instead run the following from that repository root:

```powershell
.\mvnw.cmd -f lab6\pom.xml clean package
```

The wrapper is not included in the standalone Lab 6 ZIP.

The build creates two runnable JARs under `target` (also included in this ZIP):

- `software-engineering-labs-lab6-1.0-SNAPSHOT.jar` — server
- `software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar` — client

Both include the compiled classes, the OCSF framework and Java source files.
No external libraries or JavaFX are required. Rebuild after changing source code.

## Run on one computer

Open two terminals in the `lab6` directory. Start the server in the first:

```powershell
java -jar target/software-engineering-labs-lab6-1.0-SNAPSHOT.jar 31001
```

After it prints `Server listening for connections on port 31001`, start the
client in the second:

```powershell
java -jar target/software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar localhost 31001
```

Type a chat message to see the server echo it to connected clients. Type `quit`
to disconnect; use Ctrl+C in the server terminal to stop the server. The client
also exits if the server disconnects, even while waiting for keyboard input.

Both programs default to port `3000` when no port is supplied, and the client
defaults to `localhost`. The examples use `31001` in case `3000` is already in
use. If needed, choose another available port and use it on both sides.

## Demonstrate the `send` command for the report

Stop the previous server and client. Restart the server locally in demo mode:

```powershell
java -jar target/software-engineering-labs-lab6-1.0-SNAPSHOT.jar 31001 --show-details
```

Start the client using the same client command above. Type `send`, followed by
three synthetic sample values, one per prompt:

```text
send
DemoFamily
012345678
Demo Street 10
```

The server prints the three received fields, and only the sending client receives
`Personal details received by server.` Capture both terminal windows for the report.
Without `--show-details`, the server acknowledges receipt without printing the
values. In neither mode are the personal details broadcast to other clients.
Use demo mode on a trusted local connection with sample values only.

## Run on two computers

1. Copy the server JAR to the server computer and the client JAR to the client
   computer. Install Java 21 or newer on both.
2. Connect the computers to the same trusted local network. Use a phone hotspot
   or the hotspot setup in the supplied handouts if campus Wi-Fi blocks communication.
3. On the server computer, allow inbound TCP port 31001 through the firewall
   for the trusted private network, and start the server:

   ```powershell
   java -jar software-engineering-labs-lab6-1.0-SNAPSHOT.jar 31001
   ```

4. On the server computer, run `ipconfig` and find its IPv4 address on the
   shared network. On the client computer, run (replace the sample IP address):

   ```powershell
   java -jar software-engineering-labs-lab6-1.0-SNAPSHOT-client.jar 192.168.1.20 31001
   ```

If using ngrok as described in the supplied handout, enter the forwarded host
and port as the client arguments. OCSF traffic is not encrypted or authenticated.
Do not expose the demonstration server or send real personal details over an
untrusted network or ngrok tunnel.

## Submission checklist (Lab 6, page 12)

- Screenshot of the local server and client exchanging a message.
- Phone photo showing the server and client on two physically different computers.
- Screenshot of the `send` command and receipt of the three fields on the server.
- One PDF with all three images, named `<studentID1>_<studentID2>.pdf`.
- Both runnable JAR files from `target`.

The physical network test and report photos must be completed by the students.
