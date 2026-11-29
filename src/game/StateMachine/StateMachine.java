package game.StateMachine;


import game.GameComponents.Cord;
import game.GameComponents.Ship;
import game.Player.Player;
import net.ClientHandler;
import ui.ServerWindow;

import java.io.IOException;
import java.net.ServerSocket;
import game.GameComponents.GameRules;

/*
 * A state machine was used to allow different parts of the code to be segmented
 * This is because each state or phase in this game has different code and different functions
 * putting them all into the same program would mean a lot of if statements, checking a lot conditions, and it would be a mess
 * Instead, I segmented the code into 5 parts
 *      BaordSetupState handles the code that allows the player to place there ships onto there boards
 *      GameOverState handles the code for when a player wins or loses
 *      PlayerTurnState lets the player attack a position on the baord and returns either a miss or hit depending on if there was a ship there
 *      WaitingForPlayersState waits for 2 players to connect
 */
public class StateMachine {
    public Player player1 = new Player("Player1");
    public Player player2 = new Player("Player2");

    public ClientHandler player1Client;
    public ClientHandler player2Client;

    private State currentState;
    public BoardSetupState boardSetupState = new BoardSetupState(this);
    public GameOverState gameOverState = new GameOverState(this);
    public PlayerTurnState player1TurnState = new PlayerTurnState(player1, player2, this);
    public PlayerTurnState player2TurnState = new PlayerTurnState(player2, player1, this);
    public WaitingForPlayersState waitingForPlayersState = new WaitingForPlayersState(this);

    //false only after Stop Server or the window X button
    public volatile boolean running = true;
    public ServerSocket serverSocket;
    public ServerWindow serverWindow;


    public void changeState(State newState) {

        currentState = newState;

        currentState.enter();
    }

    public void update() {
        if (currentState != null) {
            currentState.update();
        }
    }

    public void onPlayerConnected(int playerIndex, String name) {
        if (serverWindow != null) {
            serverWindow.setPlayerName(playerIndex, name);
        }
    }

    public void clearPlayerName(int playerIndex) {
        if (serverWindow != null) {
            serverWindow.clearPlayerName(playerIndex);
        }
    }

    public void clearBothPlayerNames() {
        clearPlayerName(0);
        clearPlayerName(1);
    }

    //Stop Server and the window X button. sendReturnToBoth() sends the clients to the connect to server screen
    public void requestStop() {
        running = false;
        sendReturnToBoth();
        closeConnections();
    }

    public void sendReturnToBoth() {
        if (player1Client != null) {
            player1Client.sendRaw("RETURN");
        }
        if (player2Client != null) {
            player2Client.sendRaw("RETURN");
        }
    }

    //closes the listen socket and both players. This is only for shutting the server down
    public void closeConnections() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        closeClients();
    }

    //closes the two players and leaves the listen socket open for the next match
    public void closeClients() {
        if (player1Client != null) {
            player1Client.close();
            player1Client = null;
        }
        if (player2Client != null) {
            player2Client.close();
            player2Client = null;
        }
    }

    public void prepareForNextMatch() {
        closeClients();
        player1.resetForNewMatch("Player1");
        player2.resetForNewMatch("Player2");
        player1TurnState.clearGuesses();
        player2TurnState.clearGuesses();
        clearBothPlayerNames();
    }

    //This function is used for getting the client connection needed for each player. It sends the exact ClientHandler so that the server can send a message to that client
    public void setHandler(Player player, ClientHandler handler) {
        if(player == player1)
            player1Client = handler;
        else
            player2Client = handler;
    }



    //The methods below are used for communication
    //these methods make it easy to send messages to the client as the put the message in a format that the client can read
    private ClientHandler handlerFor(Player player) {
        if(player == player1) {
            return player1Client;
        }
        return player2Client;
    }

    public void sendMessage(Player player, String message) {
        ClientHandler handler = handlerFor(player);
        if(handler == null) {
            IO.println(message);
        } else {
            handler.sendMessage(message);
        }
    }

    public void sendMessageToBothPlayers(String message) {
        sendMessage(player1, message);
        sendMessage(player2, message);
    }

    //this is used when the match is over. Sends both players into the game over screen
    public void byeBoth() {
        if (player1Client != null) {
            player1Client.bye();
        }
        if (player2Client != null) {
            player2Client.bye();
        }

    }

    //originally, each command was going to be a function that is called and you just put a message like SendMessage.
    //However, there were too many commands, so I had to make just one function that sends a message and put the commands in the message String
    public void sendRawMessage(Player player, String messgae) {
        ClientHandler handler = handlerFor(player);
        if (handler == null)
            IO.print(messgae);
        else
            handler.sendRaw(messgae);
    }

    //Forwards one chat line to both players. The name is the name from the connect to server screen.
    public void relayChat(Player player, String line) {
        if (player == null || player.name == null || line == null || !line.startsWith("CHAT ")) {
            return;
        }
        String text = line.substring(5).replace("\r\n", " ").replace("\n", " ").replace("\r", " ").trim();
        if (text.isEmpty()) {
            return;
        }
        if (text.length() > GameRules.MAX_CHAT_LENGTH) {
            text = text.substring(0, GameRules.MAX_CHAT_LENGTH);
        }
        String name = player.name.replace("\r\n", " ").replace("\n", " ").replace("\r", " ").trim();
        String chatLine = "CHAT " + name + ":" + text;
        sendRawMessage(player1, chatLine);
        sendRawMessage(player2, chatLine);
    }

    public String pollMessage(Player player) {
        ClientHandler handler = handlerFor(player);
        if (handler == null)
            return null;
        return handler.pollMessage();
    }

    public boolean lostConnection(Player player) {
        ClientHandler handler = handlerFor(player);
        return handler != null && !handler.connected;
    }
}
