package game.StateMachine;

import game.Player.Player;

/*
 * This is the game over state
 * It has 2 main functions
 *      States who won and lost and sends that information to the client
 *      Close the client connections so that they can play another game
 */
public class GameOverState implements State {
    private StateMachine stateMachine;
    private Player winner;
    private Player losser;

    public GameOverState(StateMachine stateMachine) {
        this.stateMachine = stateMachine;
    }

    @Override
    public void enter() {
        //When clicking the stop server button on the server GUI, the server could open again if it switches to this state right as the server is closed
        //this prevents that from happening
        if (!stateMachine.running) {
            return;
        }
        stateMachine.sendMessageToBothPlayers("WINNER: " + winner.name);
        stateMachine.sendMessageToBothPlayers("LOSER: " + losser.name);
        stateMachine.byeBoth();

        //names clear and the listen socket stays open for the next two players
        stateMachine.prepareForNextMatch();
        stateMachine.changeState(stateMachine.waitingForPlayersState);
    }

    @Override
    public void update() {
    }

    public void setWinner(Player winner) {
        this.winner = winner;
        if(winner == stateMachine.player1)
            losser = stateMachine.player2;
        else
            losser = stateMachine.player1;
    }
}
