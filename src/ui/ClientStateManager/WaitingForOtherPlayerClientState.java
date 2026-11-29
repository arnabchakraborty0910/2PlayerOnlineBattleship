package ui.ClientStateManager;

import java.awt.*;

/*
 * this is the WaitingForOtherPlayerClientState
 * It just waits for the other client to connect
 * Once they do, the state is moved to the PlaceShipClientState
 */
public class WaitingForOtherPlayerClientState implements ClientState{
    ClientStateMachine clientStateMachine;
    public WaitingForOtherPlayerClientState(ClientStateMachine clientStateMachine) {
        this.clientStateMachine = clientStateMachine;
    }

    @Override
    public void enter() {

    }

    @Override
    public void exit() {

    }

    @Override
    public void onClick(Point panelPoint) {

    }

    @Override
    public boolean handleLine(String line) {
        if (line.equals("SETUP")) {
            clientStateMachine.changeState(clientStateMachine.placeShipClientState);
            return true;
        }
        return false;
    }

    @Override
    public void paint(Graphics g) {

    }
}
