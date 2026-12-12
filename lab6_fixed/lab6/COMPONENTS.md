# Lab 6: Understanding the components

This guide explains the **current Lab 6 implementation**: what each part is
for and what it actually does. For build and run commands, see `README.md`.
The Lab 6 program is separate from the earlier login application.

## 1. The big picture

There are two programs:

- The **server** waits for connections and handles messages.
- A **client** connects to the server and lets a user enter messages.

One server can have several clients. The server and clients can run on one
computer or on different computers that can reach each other over a network.

```text
Client 1  <---- TCP connection ---->  Server  <---- TCP connection ---->  Client 2
```

The client needs the server's **host** (address) and **port**. `localhost`
means the client computer itself. For a different computer, use the server
computer's reachable IP address. The instructions use port `31001` explicitly;
both programs default to the original port `3000` if no port is supplied. If
the chosen port is in use, choose an available port and pass the same one to
both programs.

## 2. What is OCSF?

OCSF stands for **Object Client-Server Framework**. A framework provides
reusable building blocks so an application does not have to implement all of
the networking itself. The supplied `ocsf.zip` contains OCSF and the
SimpleChat example. Its sources were extracted into `lab6\src\main\java`;
the OCSF framework files themselves were not modified.

OCSF handles connections, sockets, sending and receiving Java objects, and
network threads. Our application supplies the behavior specific to chat and
the `send` command by extending framework classes.

An **abstract class** is an incomplete class meant to be extended. OCSF
defines methods that the application must implement, called **slots**, and
optional methods that it can override, called **hooks**.

## Map of every Java file

The drawing has two separate parts: the **active SimpleChat path**, which runs
in our exercise, and the **optional observer-based classes**, which came with
the ZIP but are not used by SimpleChat. All 14 Java files are shown.

Read `extends` as “is a specialized version of”, and `implements` as “provides
the behavior required by an interface”. `uses` means one class calls or
creates another; it does not mean they are the same object.

```text
ACTIVE SIMPLECHAT PATH

CLIENT SIDE                                               SERVER SIDE
-----------                                               -----------
  Person at keyboard                                        Server terminal
         |                                                         ^
         v                                                         | prints events
  ClientConsole.java  -- creates and uses -->  ChatClient.java     |
         |                                      |                  |
         | implements                           | extends          |
         v                                      v                  |
  ChatIF.java                         AbstractClient.java          |
  (display interface)                 (OCSF client networking)     |
         ^                                      |                  |
         | calls display                        |                  |
  ChatClient.java                               |                  |
                                               |                  |
                   Shared data:                | TCP connection   |
                   PersonalInfo.java           | carries objects  |
                   (send command object)       v                  |
                         |              ConnectionToClient.java   |
         ClientConsole creates it;      (one OCSF connection      |
         EchoServer recognizes it       thread per client)        |
                         |                     |                  |
                         +-------------------->| calls through    |
                                               v                  |
                                        AbstractServer.java       |
                                        (OCSF server networking)  |
                                               ^                  |
                                               | extends          |
                                        EchoServer.java ----------+

  Return path: EchoServer -> OCSF connection -> AbstractClient
               -> ChatClient -> ChatIF.display -> ClientConsole.
  Chat goes to all connected clients; PersonalInfo is acknowledged only to
  the client that sent it. PersonalInfo is not itself a network connection.


OPTIONAL OBSERVER-BASED PATH (included in ZIP, NOT used by our SimpleChat)

CLIENT SIDE                                      SERVER SIDE
-----------                                      -----------
ObservableClient.java                            ObservableServer.java
    | creates and uses                               | creates and uses
    v                                                v
AdaptableClient.java                             AdaptableServer.java
    | extends                                        | extends
    v                                                v
AbstractClient.java                              AbstractServer.java
    (same OCSF base as above)                        (same OCSF base as above)
    Adapter forwards events                          Adapter forwards events
    back to ObservableClient                         back to ObservableServer

                                                 ObservableOriginatorServer.java
                                                     | extends
                                                     v
                                                 ObservableServer.java
                                                     |
                                                     | sends notifications using
                                                     v
                                                 OriginatorMessage.java
                                                     |
                                                     | refers to the originating
                                                     | connection when applicable
                                                     v
                                                 ConnectionToClient.java
```

In the active path, `ChatIF` belongs to the `common` package but describes the
client's display; it is **not** a message sent to the server. `PersonalInfo`
is shared because both sides need the same class to send and receive that
object. On different computers, this means each program needs a compatible
copy of the class in its JAR.

## How the parts work together

### Starting the server

1. The server JAR starts `EchoServer.main`, which selects the port and creates
   an `EchoServer`.
2. `EchoServer` calls the inherited `AbstractServer.listen()` method.
   The OCSF server starts a listener thread that waits for connections.
3. When a client connects, OCSF creates a `ConnectionToClient` thread for
   that connection. Each connected client gets its own server-side connection.

### Starting the client

1. The client JAR starts `ClientConsole.main` with the host and port.
2. `ClientConsole` creates a `ChatClient`; its constructor calls
   `AbstractClient.openConnection()`.
3. OCSF connects to the server and starts a client reader thread, which waits
   for server messages. Meanwhile, the console reads the user's input.

### Who makes the decisions?

- **`ClientConsole`** decides whether input is `send`, `quit`, or ordinary chat.
- **`ChatClient` and `AbstractClient`** pass the message to the server; OCSF
  handles the underlying connection.
- **`ConnectionToClient` and `AbstractServer`** receive the message and invoke
  `EchoServer.handleMessageFromClient`.
- **`EchoServer`** decides whether to echo a chat message to all clients or
  acknowledge a `PersonalInfo` object only to its sender.
- On the way back, OCSF calls `ChatClient.handleMessageFromServer`, which uses
  `ChatIF.display`; `ClientConsole` displays the result.

The client terminal and server terminal are separate interfaces: the user's
input is read on the client; the server prints the messages it receives in
its own terminal.

## 3. Application classes

### `ClientConsole` — the client user interface

File: `src\main\java\org\openjfx\demo2\ClientConsole.java`

Its purpose is to interact with the user in the terminal. It:

- Starts the client with a host and port and creates a `ChatClient`.
- Reads each line typed by the user.
- Sends ordinary, non-empty lines as chat messages.
- Recognizes `send`: it asks for the details and passes them to `ChatClient`.
- Recognizes `quit`: it closes the connection and exits the input loop.
- Implements `ChatIF` so it can display messages received from the server.
- Runs keyboard input on a daemon thread; the main thread waits for the
  connection to close so the program can exit even during a blocked console read.

The `send` command asks for **last name, ID number, and address**, as specified
in Lab 6. Each field must be non-empty, but there is no ID-number or address
format check.

### `ChatClient` — the application's network client

File: `src\main\java\client\ChatClient.java`

Its purpose is to connect the user interface to OCSF networking. It **extends
`AbstractClient`**:

- Its constructor opens a connection to the server.
- `handleMessageFromClientUI` calls OCSF's `sendToServer` to send a message
  or a `PersonalInfo` object.
- `handleMessageFromServer` gives a received message to `ChatIF.display`.
- `connectionClosed` and `connectionException` report connection events.
- `quit` closes the connection; `awaitDisconnect` waits for the close or error
  notification.

### `ChatIF` — the display interface

File: `src\main\java\common\ChatIF.java`

An **interface** describes behavior a class promises to provide. `ChatIF`
declares `display(String message)`. `ClientConsole` implements it, so
`ChatClient` can request a display without needing to know the details of the
console.

### `PersonalInfo` — the `send` message

File: `src\main\java\common\PersonalInfo.java`

This object carries the details entered after `send`: last name, ID number and
address. The constructor rejects empty or blank fields.

It implements `Serializable`, allowing Java's object streams to encode the
object for transmission and reconstruct it at the other end. This is
**serialization**, not encryption.

### `EchoServer` — the application's server

File: `src\main\java\org\openjfx\demo2\EchoServer.java`

Its purpose is to decide what to do when a client connects or sends a message.
It **extends `AbstractServer`** and implements `handleMessageFromClient`:

- For a normal chat message, it prints the message in the server terminal and
  calls `sendToAllClients`, so every connected client can receive the echo,
  including the sender.
- For a `PersonalInfo` object, it reports that details arrived and sends an
  acknowledgement **only to the originating client**. It does not broadcast the
  entered values, and prints them only in the optional `--show-details` demo mode.
- Its `main` method chooses the port, creates the server and calls `listen`.
- It reports events such as server startup, client connections and errors.

With `--show-details`, the server prints the received last name, ID number and
address for the local demonstration. Use synthetic values only in that mode.

## 4. Core OCSF framework classes

These are supplied by the ZIP and provide networking to our application:

### `AbstractClient`

File: `src\main\java\ocsf\client\AbstractClient.java`

Provides the common client-side connection code:

- `openConnection` connects to the specified host and port.
- `sendToServer` sends an object over the connection.
- `closeConnection` closes it.
- A client reader thread waits for messages from the server and calls the
  application's `handleMessageFromServer` method.

`ChatClient` extends this class and implements that message-handling slot.

### `AbstractServer`

File: `src\main\java\ocsf\server\AbstractServer.java`

Provides the common server-side networking code:

- `listen` starts accepting client connections on the configured port.
- `stopListening` stops accepting new connections.
- `close` closes the server and its client connections.
- `sendToAllClients` sends a message to connected clients.
- It calls the application's `handleMessageFromClient` when a message arrives.

`EchoServer` extends this class and defines the handling of each message.

### `ConnectionToClient`

File: `src\main\java\ocsf\server\ConnectionToClient.java`

Represents one server-side connection to one client. Each connection is a
thread that receives that client's messages. Its `sendToClient` method can send
an object to that particular client; `EchoServer` uses it for the `send`
acknowledgement.

## 5. Other files included in the framework

The supplied ZIP also contains an alternative **observer-based** API. Our
SimpleChat application does **not** use these classes:

| Class | Purpose |
|---|---|
| `ObservableClient` | Lets observers receive notifications about client messages and connection events. |
| `AdaptableClient` | Internal adapter that connects `ObservableClient` to `AbstractClient`. |
| `ObservableServer` | Lets observers receive notifications about server messages and events. |
| `AdaptableServer` | Internal adapter that connects `ObservableServer` to `AbstractServer`. |
| `ObservableOriginatorServer` | An observable server that includes the originating client in notifications. |
| `OriginatorMessage` | Holds a message together with the connection that originated it. |

These are part of the supplied framework, not extra steps needed to run the
current client and server.

## 6. Follow a message through the program

### Normal chat

1. The user types `hello` in `ClientConsole`.
2. `ClientConsole` gives the string to `ChatClient`.
3. `ChatClient` uses `AbstractClient.sendToServer` to send it.
4. On the server, `ConnectionToClient` receives it and OCSF calls
   `EchoServer.handleMessageFromClient`.
5. `EchoServer` prints it and sends it to all connected clients.
6. Each client's OCSF reader receives it; `ChatClient` asks `ClientConsole` to
   display it, such as `> hello`.

### The `send` command

1. The user types `send` in `ClientConsole`.
2. The console asks for the three fields and creates a `PersonalInfo` object.
3. `ChatClient` sends the object to the server through OCSF.
4. `EchoServer` recognizes `PersonalInfo` and acknowledges it to that client.
   The acknowledgement is not sent to other clients. In optional demo mode,
   the server prints the received fields.

The connection is **not encrypted or authenticated**. Use sample values for
testing, especially on an untrusted network; do not send real identity numbers
or home addresses over an exposed connection.

## 7. Build files and runnable JARs

- `lab6\pom.xml` tells Maven how to compile the Lab 6 Java files and package
  them. It defines separate main classes for the server and client JARs.
- `lab6\target` contains the generated build output, including the two JARs.
  It is generated, not the source code.
- The **server JAR** starts `EchoServer`; the **client JAR** starts
  `ClientConsole`. Both contain the compiled classes needed by OCSF and the Java source files.
- Run `mvn clean package` from the standalone `lab6` directory with Maven
  installed. If using the original repository, its root `mvnw.cmd` is an
  alternative. The wrapper is not included in this ZIP.

A JAR packages compiled Java classes; `java -jar` runs it using the Java
runtime. If you change source code, rebuild the JARs before running them again.
