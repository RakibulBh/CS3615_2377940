import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class SharedActionState{

	private final Map<String, Double> balances = new HashMap<>();
	private boolean accessing=false; // true a thread has a lock, false otherwise
	private int threadsWaiting=0; // number of waiting writers

    // Constructor - create the accounts
	SharedActionState(double startBalance) {
		balances.put("A",startBalance);
		balances.put("B", startBalance);
		balances.put("C", startBalance);
	}

    public static synchronized void log(String message) {
        String line = LocalTime.now().withNano(0) + " [" + Thread.currentThread().getName() + "] " + message;
        System.out.println(line);
    }

    //Attempt to aquire a lock
	public synchronized void acquireLock() throws InterruptedException{
	        Thread me = Thread.currentThread(); // get a ref to the current thread
	        log("is attempting to acquire a lock!");
	        ++threadsWaiting;
		    while (accessing) {  // while someone else is accessing or threadsWaiting > 0
		      log("waiting to get a lock as someone else is accessing...");
		      //wait for the lock to be released - see releaseLock() below
		      wait();
		    }
		    // nobody has got a lock so get one
		    --threadsWaiting;
		    accessing = true;
		    log("got a lock!");
		  }

		  // Releases a lock to when a thread is finished
		  public synchronized void releaseLock() {
			  //release the lock and tell everyone
		      accessing = false;
		      notifyAll();
		      Thread me = Thread.currentThread(); // get a ref to the current thread
			   log(me.getName()+" released a lock!");
	}

    /* The processInput method */
	public synchronized String processInput(String account, String theInput) {
		    log(account + " received " + theInput);
    		String theOutput = null;

    		// Check what the client said
            String[] parts = theInput.trim().split("\\s+");
            String command = parts[0].toUpperCase();

            if (command.equals("ADD")) {
                // Add_money(account, value): ADD A 100
                if (parts.length != 3) {
                    theOutput = "ERROR usage: ADD <account> <value>";
                }
                else if (!parts[1].equalsIgnoreCase(account)) {
                    theOutput = "ERROR you can only add to your own account (" + account + ")";
                }
                else {
                    try {
                        double value = Double.parseDouble(parts[2]);
                        if (value <= 0) {
                            theOutput = "ERROR value must be positive";
                        } else {
                            double before = balances.get(account);
                            balances.put(account, before + value);
                            log(account + " ADD " + value + ": " + before + " -> " + balances.get(account));
                            theOutput = "OK " + account + "=" + balances.get(account);
                        }
                    } catch (NumberFormatException e) {
                        theOutput = "ERROR value must be a number";
                    }
                }
            }
            else if (command.equals("SUB")) {
                // Subtract_money(account, value): SUB A 50 (balance may go below zero)
                if (parts.length != 3) {
                    theOutput = "ERROR usage: SUB <account> <value>";
                }
                else if (!parts[1].equalsIgnoreCase(account)) {
                    theOutput = "ERROR you can only subtract from your own account (" + account + ")";
                }
                else {
                    try {
                        double value = Double.parseDouble(parts[2]);
                        if (value <= 0) {
                            theOutput = "ERROR value must be positive";
                        } else {
                            double before = balances.get(account);
                            balances.put(account, before - value);
                            log(account + " SUB " + value + ": " + before + " -> " + balances.get(account));
                            theOutput = "OK " + account + "=" + balances.get(account);
                        }
                    } catch (NumberFormatException e) {
                        theOutput = "ERROR value must be a number";
                    }
                }
            }
            else if (command.equals("TRANSFER")) {
                // Transfer_money(account1, account2, value): TRANSFER A B 200
                if (parts.length != 4) {
                    theOutput = "ERROR usage: TRANSFER <from> <to> <value>";
                }
                else {
                    String from = parts[1].toUpperCase();
                    String to = parts[2].toUpperCase();
                    if (!balances.containsKey(from) || !balances.containsKey(to)) {
                        theOutput = "ERROR accounts must be A, B or C";
                    }
                    else if (from.equals(to)) {
                        theOutput = "ERROR cannot transfer to the same account";
                    }
                    else {
                        try {
                            double value = Double.parseDouble(parts[3]);
                            if (value <= 0) {
                                theOutput = "ERROR value must be positive";
                            } else {
                                log("TRANSFER " + value + " before: " + from + "=" + balances.get(from) + " " + to + "=" + balances.get(to));
                                balances.put(from, balances.get(from) - value);
                                balances.put(to, balances.get(to) + value);
                                log("TRANSFER " + value + " after: " + from + "=" + balances.get(from) + " " + to + "=" + balances.get(to));
                                theOutput = "OK " + from + "=" + balances.get(from) + " " + to + "=" + balances.get(to);
                            }
                        } catch (NumberFormatException e) {
                            theOutput = "ERROR value must be a number";
                        }
                    }
                }
            }
            else {
                // Includes empty lines and anything unrecognised
                theOutput = "ERROR unknown command - use ADD, SUB or TRANSFER";
            }
 
     		//Return the output message to the ActionServer
    		log(theOutput);
    		return theOutput;
    	}
}

