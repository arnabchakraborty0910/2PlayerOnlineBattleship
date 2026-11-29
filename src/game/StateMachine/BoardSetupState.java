package game.StateMachine;

import game.GameComponents.Cord;
import game.GameComponents.GameRules;
import game.GameComponents.Ship;
import game.Player.Player;

/*
 * This is the boardSetUpState
 * This code allows for both players to set up their boards simultaneously
 * Each Client will send commands of actions they will want to preform and this program will determine if they can do these actions
 * This was done so that the game logic can be separated from the GUI. The game logic is done here while where the player clicks, what buttons does he press, is his click on the game board, and more are handled by the ClientStateMachines states
 * This makes reading the code base and debugging easier as I know if there's a game logic issue, it will be here. Otherwise, a GUI issue would be on the ClientStateMachine
 */
public class BoardSetupState implements State {
    private StateMachine stateMachine;
    private boolean leaving;//this boolean is true when the board is set up or someone disconnects


    public BoardSetupState(StateMachine s) {
        this.stateMachine = s;
    }
    @Override
    public void enter() {
        leaving = false;
        stateMachine.sendRawMessage(stateMachine.player1, "SETUP");
        stateMachine.sendRawMessage(stateMachine.player2, "SETUP");
        stateMachine.sendMessageToBothPlayers("Place your ships.");

        //instructions for the game
        stateMachine.sendMessageToBothPlayers("You and the other player place ships at the same time. Click any of the buttons on the bottom of the screen to select a ship. Then move your cursor to the grid and press left click to place the ship. Press R to rotate the ship when you haven't placed it yet. Click a ship that is already on the board to pick it up. Clear removes all of your ships on the board. When all five ships are placed, press Ships Placed.");
    }

    @Override
    public void update() {
        if (!stateMachine.running || leaving) {
            return;
        }

        if (stateMachine.lostConnection(stateMachine.player1)) {
            disconnect(stateMachine.player1);
            return;
        }
        if (stateMachine.lostConnection(stateMachine.player2)) {
            disconnect(stateMachine.player2);
            return;
        }

        //has the client sent a line for the server to check
        hasPlayerSentLine(stateMachine.player1);
        hasPlayerSentLine(stateMachine.player2);
    }

    //checks if the player has sent a line
    private void hasPlayerSentLine(Player player) {
        while (stateMachine.running && !leaving) {
            String line = stateMachine.pollMessage(player);
            if (line == null) {
                break;
            }
            apply(player, line);
        }
    }

    private void apply(Player player, String message) {
        //this is for the chat to allow players to communicate with each other
        if (message.startsWith("CHAT ")) {
            stateMachine.relayChat(player, message);
            return;
        }

        String[] parts = message.split(" ");
        if(parts.length == 0 || parts[0].isEmpty())
            return;

        if(player.setUp)
            return;

        if(parts[0].equals("PLACE")) {
            place(player, parts);
        } else if (parts[0].equals("REMOVE")) {
            remove(player, parts);
        } else if (parts[0].equals("CLEAR")) {
            clear(player);
        } else if (parts[0].equals("DONE")) {
            done(player);
        }
    }

    //places ship
    private void place(Player player, String[] parts) {
        if (parts.length != 5) {
            reject(player, "");
            return;
        }
        String name = parts[1];
        int size = GameRules.shipSize(name);
        int row = parse(parts[2]);
        int col = parse(parts[3]);

        boolean horizontal = parts[4].equals("H");
        //rejects player if ship is already there or if the orientation is not horiznotal or vertiacl(server sends something wrong)
        //the other checks are used to see if the inputs from the client are correct(Ex: not sending numbers for column, row, or ship size)
        if (size < 0 || row < 0 || col < 0 || getShip(player, name) != null || (!horizontal && !parts[4].equals("V"))) {
            reject(player, name);
            return;
        }

        Cord start = new Cord(row, col);
        Cord end = horizontal
                ? new Cord(row, col + size - 1)
                : new Cord(row + size - 1, col);

        Ship ship = new Ship(size, horizontal ? Ship.orientation.horizontal : Ship.orientation.vertical, name);

        try {
            if(!player.board.setShip(start, end, ship)) {
                reject(player, name);
                return;
            }
        } catch (Exception e) {
            reject(player, name);
            return;
        }

        setShip(player, name, ship);
        stateMachine.sendRawMessage(player, "PLACED " + name + " " + row + " " + col + " " + parts[4]);
        stateMachine.sendMessage(player, GameRules.shipLabel(name) + " placed.");

    }

    //remove ship
    private void remove(Player player, String[] parts) {
        if(parts.length != 2)
            return;

        String name = parts[1];
        Ship ship = getShip(player, name);
        if(ship != null) {
            player.board.removeShip(ship);
            setShip(player, name, null);
        }

        stateMachine.sendRawMessage(player, "REMOVED " + name);
        stateMachine.sendMessage(player, GameRules.shipLabel(name) + " removed.");
    }

    //clear board
    private void clear(Player player) {
        player.board.clearShips();
        player.Carrier = null;
        player.BattleShip = null;
        player.Destroyer = null;
        player.Submarine = null;
        player.PatrolBoat = null;
        player.setUp = false;
        stateMachine.sendRawMessage(player, "CLEARED");
        stateMachine.sendMessage(player, "Ships cleared.");
    }

    //this function is only for if one player finishes placing their ships. If the other player is not done placing their ships, then the finish method isnt called
    //this was done to allow both players to place their ships simultaneously. One player doesn't need to wait on the other before placing their ships
    private void done(Player player) {

        if (player.Carrier == null || player.BattleShip == null || player.Destroyer == null || player.Submarine == null || player.PatrolBoat == null) {
            stateMachine.sendRawMessage(player, "DONE_REJECT");
            stateMachine.sendMessage(player, "Place all 5 ships before pressing Ships Placed.");
            return;
        }
        player.setUp = true;
        Player other = (player == stateMachine.player1) ?  stateMachine.player2 : stateMachine.player1;
        //if the other player isn't set up
        if(!other.setUp) {
            stateMachine.sendRawMessage(player, "WAITING");
            stateMachine.sendMessage(player, "Waiting for " + other.name + " to finish placing ships.");
            return;
        }
        finish();
    }

    private void finish() {
        stateMachine.sendRawMessage(stateMachine.player1, "SETUP_DONE");
        stateMachine.sendRawMessage(stateMachine.player2, "SETUP_DONE");
        stateMachine.sendMessageToBothPlayers(
                "Ships are placed. " + stateMachine.player1.name + " shoots first.");
        leaving = true;
        stateMachine.changeState(stateMachine.player1TurnState);
    }

    private void reject(Player player, String name) {
        stateMachine.sendRawMessage(player, "REJECT " + name);
        stateMachine.sendMessage(player, "This isn't a possible place to put this ship.");
    }

    private void disconnect(Player player) {
        leaving = true;
        Player winner = (player == stateMachine.player1) ? stateMachine.player2 : stateMachine.player1;
        stateMachine.gameOverState.setWinner(winner);
        stateMachine.changeState(stateMachine.gameOverState);
    }


    //this is just a helper function so that I don't have to write these 5 lines of code constantly. Turns a string into an int
    private int parse(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private Ship getShip(Player player, String name) {
        if (name.equals("Carrier")) return player.Carrier;
        if (name.equals("BattleShip")) return player.BattleShip;
        if (name.equals("Destroyer")) return player.Destroyer;
        if (name.equals("Submarine")) return player.Submarine;
        if (name.equals("PatrolBoat")) return player.PatrolBoat;
        return null;
    }

    private void setShip(Player player, String name, Ship ship) {
        if (name.equals("Carrier")) player.Carrier = ship;
        else if (name.equals("BattleShip")) player.BattleShip = ship;
        else if (name.equals("Destroyer")) player.Destroyer = ship;
        else if (name.equals("Submarine")) player.Submarine = ship;
        else if (name.equals("PatrolBoat")) player.PatrolBoat = ship;
    }

}
