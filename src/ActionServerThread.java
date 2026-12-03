import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class ActionServerThread extends Thread {


    private Socket actionSocket = null;
    private final SharedActionState mySharedActionStateObject;
    private final String myActionServerThreadName;
    private String myAccount = null;

    //Setup the thread
    public ActionServerThread(Socket actionSocket, String ActionServerThreadName, SharedActionState SharedObject) {
	    super(ActionServerThreadName);
        this.actionSocket = actionSocket;
        mySharedActionStateObject = SharedObject;
        myActionServerThreadName = ActionServerThreadName;
    }

    public void run() {
        try {
            SharedActionState.log("initialising.");
            PrintWriter out = new PrintWriter(actionSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(actionSocket.getInputStream()));
            String inputLine, outputLine;
            String idLine = in.readLine();
            String[] idParts = (idLine == null) ? new String[0] : idLine.trim().split("\\s+");

            if (idParts.length == 2 && idParts[0].equalsIgnoreCase("ID") && idParts[1].toUpperCase().matches("[ABC]")) {
                myAccount = idParts[1].toUpperCase();
                SharedActionState.log("serving account " + myAccount);
                out.println("WELCOME " + myAccount);
            } else {
                out.println("ERROR unknown client - first message must be ID A, ID B or ID C");
                actionSocket.close();
                return;                                         // stop this thread
            }

            while ((inputLine = in.readLine()) != null) {
                // Get a lock first
                mySharedActionStateObject.acquireLock();
                try {
                    outputLine = mySharedActionStateObject.processInput(myAccount, inputLine);
                } finally {
                    mySharedActionStateObject.releaseLock();
                }
                out.println(outputLine);
            }

            SharedActionState.log("client " + myAccount + " disconnected");
            out.close();
            in.close();
            actionSocket.close();

        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            SharedActionState.log("was interrupted while waiting for the lock: " + e);
        }
    }
}