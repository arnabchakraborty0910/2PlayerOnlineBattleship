package game.GameComponents;

public class Board {
    //null is a empty space, not null is a ship that is in that spot
    public Ship[][] board;


    public Board() {
        board = new Ship[GameRules.BOARD_SIZE][GameRules.BOARD_SIZE];
    }

    /*
     * This method checks if a ship can be placed on a certain coordinate
     *
     * The GameException is thrown when the start and end coordinates aren't in a line.
     * There either not vertical or horizontal
     *
     * otherwise, if any other issues pop up, the function returns false
     *
     * This was done so that I can distinguish between simple errors like coordinates out of the board to more complex issues like the start and end coordinates not lining upt
     *
     */
    public boolean setShip(Cord start, Cord end, Ship ship) throws GameException {
        if (start.row < 0 || start.row >= GameRules.BOARD_SIZE || start.col < 0 || start.col >= GameRules.BOARD_SIZE) {
            return false;
        }
        if (end.row < 0 || end.row >= GameRules.BOARD_SIZE || end.col < 0 || end.col >= GameRules.BOARD_SIZE) {
            return false;
        }

        if (start.row == end.row) {

            //this is done to ensure that the start coordinate is always to the left the right coordinate
            if (end.col < start.col) {
                return false;
            }

            int length = end.col - start.col + 1;

            if (length != ship.size) {
                return false;
            }
            for (int i = 0; i < length; i++) {
                if (board[start.row][start.col + i] != null) {
                    return false;
                }
            }

            ship.setCords(start, end);
            for (int i = 0; i < length; i++) {
                board[start.row][start.col + i] = ship;
            }
            return true;
        } else if (start.col == end.col) {
            //this is done to ensure that the start coordinate is always above the right coordinate
            if (end.row < start.row) {
                return false;
            }
            int length = end.row - start.row + 1;
            if (length != ship.size) {
                return false;
            }
            for (int i = 0; i < length; i++) {
                if (board[start.row + i][start.col] != null) {
                    return false;
                }
            }
            ship.setCords(start, end);
            for (int i = 0; i < length; i++) {
                board[start.row + i][start.col] = ship;
            }
            return true;
        } else {
            throw new GameException("Col or Row dont equal");
        }


    }

    public void removeShip(Ship ship) {
        for (int row = 0; row < GameRules.BOARD_SIZE; row++) {
            for (int col = 0; col < GameRules.BOARD_SIZE; col++) {
                if (board[row][col] == ship) {
                    board[row][col] = null;
                }
            }
        }
    }

    public void clearShips() {
        for (int row = 0; row < GameRules.BOARD_SIZE; row++) {
            for (int col = 0; col < GameRules.BOARD_SIZE; col++) {
                board[row][col] = null;
            }
        }
    }

    public Ship checkSpot(Cord c) {
        return board[c.row][c.col];
    }


}