package game.StateMachine;

import game.GameComponents.GameRules;
import game.Player.Player;
import net.ClientHandler;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

/*
 * This is the WaitingForPlayerState
 * This state waits for 2 clients to join the game before switching states to BoardSetUpState
 */
public class WaitingForPlayersState implements State {
    private StateMachine stateMachine;

    public WaitingForPlayersState(StateMachine stateMachine) {
        this.stateMachine = stateMachine;
    }
    @Override
    public void enter() {
        setUpServer();
    }

    //these are empty for this state but other states use these functions
    @Override
    public void update() {
    }

    public void setUpServer() {
        try {
            //opens the socket for connection
            if (stateMachine.serverSocket == null || stateMachine.serverSocket.isClosed()) {
                ServerSocket server = new ServerSocket(GameRules.DEFAULT_SERVER_PORT);
                server.setSoTimeout(500);//this is the time the server is willing to accept a client
                stateMachine.serverSocket = server;
            }

            while (stateMachine.running && connectedCount() < GameRules.MAX_PLAYERS) {
                dropIfGone(stateMachine.player1, 0);
                dropIfGone(stateMachine.player2, 1);
                if (!stateMachine.running || connectedCount() >= GameRules.MAX_PLAYERS) {
                    break;
                }

                Socket client;
                try {
                    client = stateMachine.serverSocket.accept();
                } catch (SocketTimeoutException timeout) {
                    continue;
                }
                if (!stateMachine.running) {
                    client.close();
                    return;
                }

                int slot = firstOpenSlot();
                Player player = (slot == 0) ? stateMachine.player1 : stateMachine.player2;
                ClientHandler handler = new ClientHandler(client, player);
                new Thread(handler).start();
                stateMachine.setHandler(player, handler);


                //checks if the name of the user is not empty, then sets it to the player name.
                //used for showing who wins and loses for the Game Over Screen
                String nameLine = handler.waitForMessage();
                if (!stateMachine.running) {
                    return;
                }
                if (!handler.connected || nameLine == null || !nameLine.startsWith("NAME ")) {
                    handler.close();
                    stateMachine.setHandler(player, null);
                    stateMachine.clearPlayerName(slot);
                    continue;
                }
                String name = nameLine.substring("NAME ".length()).trim();
                if (name.isEmpty()) {
                    handler.close();
                    stateMachine.setHandler(player, null);
                    stateMachine.clearPlayerName(slot);
                    continue;
                }
                player.name = name;
                handler.sendMessage("You are " + player.name + ".");
                stateMachine.onPlayerConnected(slot, player.name);
            }

            if (stateMachine.running && connectedCount() == GameRules.MAX_PLAYERS) {
                stateMachine.changeState(stateMachine.boardSetupState);
            }
        } catch (Exception e) {
            if (stateMachine.running) {
                e.printStackTrace();
            }
        }
    }

    //player 1 is the first open row. A player who leaves before the match starts frees that row
    private int firstOpenSlot() {
        if (stateMachine.player1Client == null || !stateMachine.player1Client.connected) {
            return 0;
        }
        return 1;
    }

    private int connectedCount() {
        int count = 0;
        if (stateMachine.player1Client != null && stateMachine.player1Client.connected) {
            count++;
        }
        if (stateMachine.player2Client != null && stateMachine.player2Client.connected) {
            count++;
        }
        return count;
    }

    private void dropIfGone(Player player, int slot) {
        ClientHandler handler = (slot == 0) ? stateMachine.player1Client : stateMachine.player2Client;
        if (handler != null && !handler.connected) {
            handler.close();
            stateMachine.setHandler(player, null);
            stateMachine.clearPlayerName(slot);
        }
    }
}
