package net;

import game.Player.Player;
import game.StateMachine.StateMachine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/*
 * This is the ClientHandler
 * This is the server side of the connection
 * Everything in this class allows the server to communicate with the client. Each time a Client connects, the server makes a new Client Handler that manages this connection on a new Thread. Allows for multiple clients to connect to the server
 * The ClientConnection is the opposite as that's the client taking to and receiving messages from the server.
 */
public class ClientHandler implements Runnable {
    private Socket client;
    private Player player;
    private BufferedReader in;
    private PrintWriter out;
    public boolean connected = true;
    //this is a queue that stores all the messages from the client. BlockingQueue is a thread safe queue
    private final BlockingQueue<String> inbox = new LinkedBlockingQueue<>();


    public ClientHandler(Socket s, Player p) {
        this.client = s;
        this.player = p;
        try {
             in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             out = new PrintWriter(client.getOutputStream(), true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
       try {
           String line;
           while(connected && (line = in.readLine()) != null) {
               inbox.put(line);
           }
       } catch (Exception e) {
           IO.println(player.name  + " disconnected");
       } finally {
           connected = false;
       }



    }

    //communication methods that commuincate with the server

    public void sendMessage(String message) {
        if (out != null) {
            out.println("SEND " + message);
        } else {
            connected = false;
        }
    }

    public String waitForMessage() {
        while (connected) {
            //checks for a line every 500 milliseconds
            String line = inbox.poll();
            if (line != null) {
                return line;
            }
        }

        return null;
    }

    public void bye() {
        if(out != null) {
            out.println("BYE");
        }
    }


    //closes the client socket
    public void close() {
        connected = false;
        try {
            client.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendRaw(String line) {
        if (out != null) {
            out.println(line);
        } else {
            connected = false;
            IO.println(player.name + " isn't connected");
        }
    }

    //returns the oldest line that THIS player has sent
    public String pollMessage() {
        return inbox.poll();
    }
}
