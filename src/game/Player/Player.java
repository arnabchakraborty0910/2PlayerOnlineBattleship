package game.Player;

import game.GameComponents.Board;
import game.GameComponents.Ship;

//This Player class is needed because it keeps track of the ships the player has and checks if they have lost
//This allows for other parts of the code to only hold 2 player instead of 10 ships reducing the clutter for other classes
public class Player {
    public Ship Carrier;
    public Ship BattleShip;
    public Ship Destroyer;
    public Ship Submarine;
    public Ship PatrolBoat;
    public Board board;
    public boolean setUp;
    public String name;

    public Player(String name) {
        setUp = false;
        board = new Board();
        this.name = name;
    }

    public void resetForNewMatch(String name) {
        Carrier = null;
        BattleShip = null;
        Destroyer = null;
        Submarine = null;
        PatrolBoat = null;
        board = new Board();
        setUp = false;
        this.name = name;
    }

    public boolean checkIfPlayerLost() {
        if(Carrier.sunk
            && BattleShip.sunk
            && Destroyer.sunk
            && Submarine.sunk
            && PatrolBoat.sunk)
            return true;

        return false;
    }
}


