import java.io.*;
import java.net.*;

public class ClientB {
    public static void main(String[] args) throws IOException {

        // Set up the socket, in and out variables
        String clientID = "B";
        Socket ActionClientSocket = null;
        PrintWriter out = null;
        BufferedReader in = null;
        int ActionSocketNumber = 4545;
        String ActionServerName = "localhost";
        String ActionClientID = "ClientB";

        try {
            ActionClientSocket = new Socket(ActionServerName, ActionSocketNumber);
            out = new PrintWriter(ActionClientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(ActionClientSocket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: localhost ");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: "+ ActionSocketNumber);
            System.exit(1);
        }

        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
        String fromServer;
        String fromUser;

        System.out.println("Initialised " + ActionClientID + " client and IO connections");

        System.out.println(ActionClientID + " sending ID " + clientID + " to ActionServer");
        out.println("ID " + clientID);
        fromServer = in.readLine();
        System.out.println(ActionClientID + " received " + fromServer + " from ActionServer");
        System.out.println("Commands: ADD " + clientID + " <value> | SUB " + clientID + " <value> | TRANSFER <from> <to> <value>");

        // This is modified as it's the client that speaks first
        while (true) {

            fromUser = stdIn.readLine();
            if (fromUser != null && !fromUser.trim().isEmpty()) {
                System.out.println(ActionClientID + " sending " + fromUser + " to ActionServer");
                out.println(fromUser);
                fromServer = in.readLine();
                System.out.println(ActionClientID + " received " + fromServer + " from ActionServer");
            }
        }

        // Tidy up - not really needed due to true condition in while loop
        //  out.close();
        // in.close();
        // stdIn.close();
        // ActionClientSocket.close();
    }
}