package game.GameComponents;
/*
 * this exception class is used incase anything goes wrong in the logic of the game(putting ships into the board, Setting a ships coordinates, etc)
 */
public class GameException extends Exception {
    public GameException(String e) {
        super(e);
    }
}