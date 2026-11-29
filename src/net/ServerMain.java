package net;

import game.GameComponents.GameRules;
import game.StateMachine.StateMachine;

import ui.ServerWindow;

import javax.swing.SwingUtilities;

//starting point for the server
public class ServerMain {
    public static void main(String args[]) {
        StateMachine stateMachine = new StateMachine();
        try {
            //creates server GUI
            SwingUtilities.invokeAndWait(() -> {
                ServerWindow window = new ServerWindow(stateMachine);
                stateMachine.serverWindow = window;
                window.setVisible(true);
            });
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        ServerMain main = new ServerMain(stateMachine);
        main.setUpServer();
    }

    private StateMachine stateMachine;
    private Thread[] threads = new Thread[GameRules.MAX_PLAYERS];
    private ClientHandler[] clientHandlers = new ClientHandler[GameRules.MAX_PLAYERS];

    public ServerMain(StateMachine stateMachine) {
        this.stateMachine = stateMachine;
    }



    //this makes sure that the state machine keeps running until the server shuts down
    public void setUpServer() {
        try {
            stateMachine.changeState(stateMachine.waitingForPlayersState);
            while (stateMachine.running) {
                stateMachine.update();
            }
        } finally {
            stateMachine.closeConnections();
            if (stateMachine.serverWindow != null) {
                SwingUtilities.invokeLater(() -> stateMachine.serverWindow.dispose());
            }
        }


    }



}
