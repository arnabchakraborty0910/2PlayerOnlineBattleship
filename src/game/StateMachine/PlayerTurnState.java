package game.StateMachine;

import game.GameComponents.Cord;
import game.GameComponents.GameRules;
import game.GameComponents.Ship;
import game.Player.Player;

/*
 * This is the PlayerTurnState
 * it allows the player(attacker) to guess a spot, then it checks if there's a ship at this spot and says miss or hit(miss for nothing in that spot. Hit for when you hit a ship) for the other player(the defender)
 *
 */
public class PlayerTurnState implements State {
    private StateMachine stateMachine;
    //this holds all the guess the player has made previously, the ships they have hit, and the empty spaces
    //key: _ -> miss, O -> not guessed, X -> hit
    //This allows the program to keep track of the guess already made, and the positions those guesses are at
    private char[][] guesses;
    private Player attacker;
    private Player defender;
    private boolean leaving;//this boolean it turned true when th epayer has completed there turn

    public PlayerTurnState(Player attacker, Player defender, StateMachine stateMachine) {
        this.attacker = attacker;
        this.defender = defender;
        this.stateMachine = stateMachine;
    }
    @Override
    public void enter() {
        leaving = false;
        if (guesses != null) {
            announceTurn();
            return;
        }

        guesses = new char[GameRules.BOARD_SIZE][GameRules.BOARD_SIZE];

        for(int i = 0; i < guesses.length; i++) {
            for(int j = 0; j < guesses[i].length; j++) {
                guesses[i][j] = 'O';
            }
        }

        announceTurn();

        //tutorial message sent to the client
        stateMachine.sendMessageToBothPlayers("On your turn, click a cell on the Attacks board to fire. A black cell is a hit. A circle is a miss. Hits on your own ships show on the Ships board. Wait for your turn before you fire. The Server box says whose turn it is.");

    }

    @Override
    public void update() {
        if (!stateMachine.running) {
            return;
        }

        if (stateMachine.lostConnection(attacker)) {
            disconnect(attacker);
            return;
        }
        if (stateMachine.lostConnection(defender)) {
            disconnect(defender);
            return;
        }

        //has the client sent a line for the server to check
        hasPlayerSentLine(stateMachine.player1);
        hasPlayerSentLine(stateMachine.player2);
    }

    //Announces to every player whether it's their turn or if they have to wait
    private void announceTurn() {
        sendOwnHits();
        stateMachine.sendRawMessage(attacker, "TURN");
        stateMachine.sendMessage(attacker, "Your turn.");
        stateMachine.sendRawMessage(defender, "WAIT");
        stateMachine.sendMessage(defender, "It is " + attacker.name + "'s turn.");
    }

    //Gives all the ships for the attacker. This is used to display the areas that the other player has already hit.
    //Basically shows the attacker which locations the other player has hit and what ships have sunk
    private void sendOwnHits() {
        Ship[][] board = attacker.board.board;
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                Ship ship = board[row][col];
                if (ship != null && ship.isHit(new Cord(row, col))) {
                    stateMachine.sendRawMessage(attacker, "OWN_HIT " + row + " " + col);
                }
            }
        }
    }

    private void hasPlayerSentLine(Player player) {
        while (stateMachine.running && !leaving) {
            String line = stateMachine.pollMessage(player);
            if (line == null) {
                break;
            }
            apply(player, line);
        }
    }

    private void apply(Player player, String line) {
        //this is for the chat to allow players to communicate with each other
        if (line.startsWith("CHAT ")) {
            stateMachine.relayChat(player, line);
            return;
        }

        String[] parts = line.split(" ");
        //checks for right command at start
        if (parts.length == 0 || parts[0].isEmpty() || !parts[0].equals("FIRE")) {
            return;
        }

        //checks if player is attacker
        if (player != attacker) {
            stateMachine.sendMessage(player, "It is not your turn.");
            return;
        }

        //checks if the message is the right length
        if (parts.length != 3) {
            rejectShot("Click a cell on the Attacks board.");
            return;
        }

        //checks if position is on the baord
        int row = parse(parts[1]);
        int col = parse(parts[2]);
        if (row < 0 || row >= GameRules.BOARD_SIZE || col < 0 || col >= GameRules.BOARD_SIZE) {
            rejectShot("That is not on the board. Try again.");
            return;
        }

        //checks if spot has already been guessed
        if (guesses[row][col] != 'O') {
            rejectShot("You already guessed that spot. Try again.");
            return;
        }

        //checks if there's a ship on that spot
        Cord guess = new Cord(row, col);
        Ship potentialShip = defender.board.checkSpot(guess);
        String results;
        if (potentialShip == null) {
            guesses[row][col] = '_';
            stateMachine.sendRawMessage(attacker, "SHOT MISS " + row + " " + col);
            results = "MISS";
        } else {
            guesses[row][col] = 'X';
            potentialShip.hit(guess);
            stateMachine.sendRawMessage(attacker, "SHOT HIT " + row + " " + col);
            results = "HIT";
            if (potentialShip.sunk) {
                results = "SHIP SUNK: " + potentialShip.name;
            }
        }
        stateMachine.sendMessageToBothPlayers(attacker.name + " fired at row " + row + " col " + col + ": " + results);

        if (defender.checkIfPlayerLost()) {
            leaving = true;
            stateMachine.gameOverState.setWinner(attacker);
            stateMachine.changeState(stateMachine.gameOverState);
            return;
        }
        leaving = true;
        if (attacker == stateMachine.player1) {
            stateMachine.changeState(stateMachine.player2TurnState);
        } else {
            stateMachine.changeState(stateMachine.player1TurnState);
        }
    }

    private void rejectShot(String reason) {
        stateMachine.sendRawMessage(attacker, "SHOT_REJECT");
        stateMachine.sendMessage(attacker, reason);
    }

    private void disconnect(Player player) {
        leaving = true;
        Player winner = (player == stateMachine.player1) ? stateMachine.player2 : stateMachine.player1;
        stateMachine.gameOverState.setWinner(winner);
        stateMachine.changeState(stateMachine.gameOverState);
    }

    //converts String to ints. Used because typing all this out is really repetitive
    private int parse(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    //If a new match is started, the board needs to be cleared. This function clears the board of guesses to allow the game to reset
    public void clearGuesses() {
        guesses = null;
        leaving = false;
    }
}
