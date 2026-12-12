package org.openjfx.demo2;// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import common.PersonalInfo;

import java.io.IOException;

/**
 * This class overrides some of the methods in the abstract 
 * superclass in order to give more functionality to the server.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;re
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Paul Holden
 * @version July 2000
 */
public class EchoServer extends AbstractServer 
{
  //Class variables *************************************************
  
  /**
   * The default port to listen on.
   */
  final public static int DEFAULT_PORT = 3000;
  private final boolean showDetails;
  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the echo server.
   *
   * @param port The port number to connect on.
   */
  public EchoServer(int port) 
  {
    this(port, false);
  }

  public EchoServer(int port, boolean showDetails)
  {
    super(port);
    this.showDetails = showDetails;
  }

  
  //Instance methods ************************************************
  
  /**
   * This method handles any messages received from the client.
   *
   * @param msg The message received from the client.
   * @param client The connection from which the message originated.
   */
  public void handleMessageFromClient
    (Object msg, ConnectionToClient client)
  {
    if (msg instanceof PersonalInfo info) {
      if (showDetails) {
        System.out.println("Received personal details from " + client + ":\n"
            + "Last name: " + info.getLastName() + "\n"
            + "ID number: " + info.getIdNumber() + "\n"
            + "Address: " + info.getAddress());
      } else {
        System.out.println("Received personal details from " + client
            + " (values are not logged or broadcast).");
      }
      try {
        client.sendToClient("Personal details received by server.");
      } catch (IOException exception) {
        System.err.println("Could not acknowledge personal details: "
            + exception.getMessage());
      }
      return;
    }
    System.out.println("Message received: " + msg + " from " + client);
    this.sendToAllClients(msg);
  }

    
  /**
   * This method overrides the one in the superclass.  Called
   * when the server starts listening for connections.
   */
  protected void serverStarted()
  {
    System.out.println
      ("Server listening for connections on port " + getPort());
  }
  
  /**
   * This method overrides the one in the superclass.  Called
   * when the server stops listening for connections.
   */
  protected void serverStopped()
  {
    System.out.println
      ("Server has stopped listening for connections.");
  }

  @Override
  protected void clientConnected(ConnectionToClient client)
  {
    System.out.println("Client connected: " + client);
  }

  @Override
  protected synchronized void clientDisconnected(ConnectionToClient client)
  {
    System.out.println("Client disconnected: " + client);
  }

  @Override
  protected void listeningException(Throwable exception)
  {
    System.err.println("Server listening failed: " + exception.getMessage());
  }
  
  //Class methods ***************************************************
  
  /**
   * This method is responsible for the creation of 
   * the server instance (there is no UI in this phase).
   *
   * @param args[0] The port number to listen on.  Defaults to 3000
   *          if no argument is entered.
   */
  public static void main(String[] args) 
  {
    int port = DEFAULT_PORT;
    boolean showDetails = false;
    boolean portSpecified = false;
    for (String arg : args) {
      if ("--show-details".equals(arg) && !showDetails) {
        showDetails = true;
      } else if (!portSpecified) {
        try {
          port = Integer.parseInt(arg);
          if (port < 1 || port > 65535) {
            throw new NumberFormatException("port out of range");
          }
          portSpecified = true;
        } catch (NumberFormatException exception) {
          System.err.println("Port must be an integer from 1 to 65535.");
          System.err.println("Usage: java -jar lab6-server.jar [port] [--show-details]");
          return;
        }
      } else {
        System.err.println("Usage: java -jar lab6-server.jar [port] [--show-details]");
        return;
      }
    }

    if (showDetails) {
      System.out.println("Demo mode: personal details will be printed on the server. Use sample values only.");
    }
    EchoServer sv = new EchoServer(port, showDetails);
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        sv.close();
      } catch (IOException exception) {
        System.err.println("Could not close server: " + exception.getMessage());
      }
    }, "echo-server-shutdown"));
    try {
      sv.listen();
    } catch (IOException exception) {
      System.err.println("Could not listen on port " + port + ": " + exception.getMessage());
    }
  }
}
//End of org.openjfx.demo2.EchoServer class
