package game.StateMachine;

//This is the interface for all the states in State machine
public interface State {

    /*
     * enter state is called when the state has just switched
     * It's used to set up the different states(Examples: Set variables to certain values, send things to the players, etc)
     */
    void enter();

    /*
     * This is the update function
     * This is called continuously throughout the program and is only not called when the server shuts down
     * Used for a lot of different aspects of the game. Some of these include
     *  for checking certain conditions
     *  seeing if the server is online
     *  doing certain actions when the player does something in the game
     *  and more
     */
    void update();

    /*
     * all states use enter but not all states use update
     * However, update is in the state interface because in ServerMain, the code doesn't have to check what state the state machine is in. Instead, it can just call update, and it will run the update function in that class regardless of what state the state machine is in
     */
}
