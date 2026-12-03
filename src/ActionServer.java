import java.net.*;
import java.io.*;

public class ActionServer {
  public static void main(String[] args) throws IOException {

	ServerSocket ActionServerSocket = null;
    boolean listening = true;
    String ActionServerName = "ActionServer";
    int ActionServerNumber = 4545;
    
    double startingBalance = 1000.00;

    //Create the shared object in the global scope...
    SharedActionState ourSharedActionStateObject = new SharedActionState(startingBalance);
        
    // Make the server socket
    try {
      ActionServerSocket = new ServerSocket(ActionServerNumber);
    } catch (IOException e) {
      System.err.println("Could not start " + ActionServerName + " specified port.");
      System.exit(-1);
    }

    // Accept the three clients; order doesn't matter as each sends its ID first
    SharedActionState.log("Moose Bank started: A=1000 B=1000 C=1000");
    
    while (listening){
      new ActionServerThread(ActionServerSocket.accept(), "ActionServerThread1", ourSharedActionStateObject).start();
      new ActionServerThread(ActionServerSocket.accept(), "ActionServerThread2", ourSharedActionStateObject).start();
      new ActionServerThread(ActionServerSocket.accept(), "ActionServerThread3", ourSharedActionStateObject).start();
      SharedActionState.log("All 3 clients connected, threads started");
    }
    ActionServerSocket.close();
  }
}