package ui.ClientStateManager;

import ui.GamePanel;

import java.awt.*;

/*
 * This is the ClientStateMachine
 * Its main function is to separate the GUI code and communication with server code for each state
 * This prevents the creation of one giant script with everything as that would cause problems including
 *      Having to make alot of booleans for checks
 *      Creating one large script that is difficult to read
 *      and more
 */
public class ClientStateMachine  {
    private ClientState currentState;

    //different states
    public ConnectClientState connectClientState = new ConnectClientState(this);
    public GameOverClientState gameOverClientState = new GameOverClientState(this);
    public PlaceShipClientState placeShipClientState = new PlaceShipClientState(this);
    public PlayerTurnClientState playerTurnClientState = new PlayerTurnClientState(this);
    public WaitingForOtherPlayerClientState waitingForOtherPlayerClientState = new WaitingForOtherPlayerClientState(this);

    public GamePanel panel;

    public void changeState(ClientState newState) {

        if (currentState != null) {
            currentState.exit();
        }

        currentState = newState;

        currentState.enter();
    }

    //GamePanel calls these three. Each one forwards to the current state.
    //This prevents other parts of the program from having to check which state the ClientStateManager is in, and instead, they can call these functions and they will call the right functions automatically
    public void onClick(Point panelPoint) {
        if (currentState != null) {
            currentState.onClick(panelPoint);
        }
    }
    public boolean handleLine(String line) {
        if (currentState == null) {
            return false;
        }
        return currentState.handleLine(line);
    }
    public void paint(Graphics g) {
        if (currentState != null) {
            currentState.paint(g);
        }
    }
}
