package net;

import game.GameComponents.GameRules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;
import java.net.InetSocketAddress;

/*
 * this class is a contianer for all the things needed to communicate with the server
 * Holds the Socket, BufferedReader(read input from server), the PrintWriter(send input too server), and a lambda function(see more information below)
 * This is the Client side of the connection. It receives messages from the server and sends to the server
 * ClientHandler is the server side of the connection
 */
public class ClientConnection {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    //this just stores a lambda function
    //read loop calls accept(line) to call the lambda function when the server sends a message
    //In GamePanel, this would be the method onServerLine
    //This is used because it allows the GamePanel to run a function when it receives a message from the server
    private final Consumer<String> onLine;

    //sets up client connection to server
    public ClientConnection(String host, Consumer<String> onLine) throws IOException {
        this.onLine = onLine;
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, GameRules.DEFAULT_SERVER_PORT), GameRules.CONNECT_TIMEOUT_MS);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        Thread reader = new Thread(this::readLoop);
        reader.start();
    }

    public void send(String line) {
        out.println(line);
    }

    //closes the client socket
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void readLoop() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                onLine.accept(line);//this just runs the lambda function when the server sends something
            }
        } catch (IOException e) {
            //failed read calls this
            onLine.accept("BYE");
        }
    }
}