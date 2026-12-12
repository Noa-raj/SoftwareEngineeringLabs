package org.openjfx.demo2;// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

import client.ChatClient;
import common.ChatIF;
import common.PersonalInfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * This class constructs the UI for a chat client.  It implements the
 * chat interface in order to activate the display() method.
 * Warning: Some of the code here is cloned in ServerConsole 
 *
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Dr Timothy C. Lethbridge  
 * @author Dr Robert Lagani&egrave;re
 * @version July 2000
 */
public class ClientConsole implements ChatIF 
{
  //Class variables *************************************************
  
  /**
   * The default port to connect on.
   */
  final public static int DEFAULT_PORT = 3000;
  final public static String DEFAULT_HOST = "localhost";
  
  //Instance variables **********************************************
  
  /**
   * The instance of the client that created this ConsoleChat.
   */
  ChatClient client;

  
  //Constructors ****************************************************

  /**
   * Constructs an instance of the org.openjfx.demo2.ClientConsole UI.
   *
   * @param host The host to connect to.
   * @param port The port to connect on.
   */
  public ClientConsole(String host, int port) throws IOException 
  {
    client = new ChatClient(host, port, this);
  }

  
  //Instance methods ************************************************
  
  /**
   * This method waits for input from the console.  Once it is 
   * received, it sends it to the client's message handler.
   */
  public void accept() 
  {
    BufferedReader fromConsole =
        new BufferedReader(new InputStreamReader(System.in));
    System.out.println("Connected. Type a message, 'send' to send your details, or 'quit' to exit.");
    try {
      String message;
      while ((message = fromConsole.readLine()) != null) {
        String command = message.trim();
        if ("quit".equalsIgnoreCase(command)) {
          break;
        }
        if ("send".equalsIgnoreCase(command)) {
          display("The connection is not encrypted. Use sample values on an untrusted network.");
          PersonalInfo personalInfo = readPersonalInfo(fromConsole);
          if (personalInfo != null) {
            client.handleMessageFromClientUI(personalInfo);
          }
        } else if (!command.isEmpty()) {
          client.handleMessageFromClientUI(message);
        }
      }
    } catch (IOException exception) {
      display("Could not read from the console: " + exception.getMessage());
    } finally {
      client.quit();
    }
  }

  private PersonalInfo readPersonalInfo(BufferedReader input) throws IOException {
    String lastName = readRequired(input, "Last name: ");
    if (lastName == null) {
      return null;
    }
    String idNumber = readRequired(input, "ID number: ");
    if (idNumber == null) {
      return null;
    }
    String address = readRequired(input, "Address: ");
    if (address == null) {
      return null;
    }
    return new PersonalInfo(lastName, idNumber, address);
  }

  private String readRequired(BufferedReader input, String prompt) throws IOException {
    while (true) {
      System.out.print(prompt);
      System.out.flush();
      String value = input.readLine();
      if (value == null) {
        return null;
      }
      if (!value.isBlank()) {
        return value.trim();
      }
      display("This field is required.");
    }
  }

  /**
   * This method overrides the method in the ChatIF interface.  It
   * displays a message onto the screen.
   *
   * @param message The string to be displayed.
   */
  public void display(String message) 
  {
    System.out.println("> " + message);
  }

  
  //Class methods ***************************************************
  
  /**
   * This method is responsible for the creation of the Client UI.
   *
   * @param args[0] The host to connect to.
   */
  public static void main(String[] args) 
  {
    if (args.length > 2) {
      System.err.println("Usage: java -jar lab6-client.jar [host] [port]");
      return;
    }
    String host = args.length >= 1 ? args[0] : DEFAULT_HOST;
    int port = DEFAULT_PORT;
    if (args.length == 2) {
      try {
        port = Integer.parseInt(args[1]);
        if (port < 1 || port > 65535) {
          throw new NumberFormatException("port out of range");
        }
      } catch (NumberFormatException exception) {
        System.err.println("Port must be an integer from 1 to 65535.");
        return;
      }
    }
    if (host.isBlank()) {
      System.err.println("Host must not be empty.");
      return;
    }
    try {
      ClientConsole console = new ClientConsole(host, port);
      // Console reads may block indefinitely. A daemon input thread allows
      // the application to terminate when the network connection closes.
      Thread inputThread = new Thread(console::accept, "console-input");
      inputThread.setDaemon(true);
      inputThread.start();
      try {
        console.client.awaitDisconnect();
      } catch (InterruptedException exception) {
        console.client.quit();
        Thread.currentThread().interrupt();
      }
    } catch (IOException exception) {
      System.err.println("Could not connect to " + host + ":" + port + ": "
          + exception.getMessage());
    }
  }
}
//End of ConsoleChat class
