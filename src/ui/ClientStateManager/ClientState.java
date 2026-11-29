package ui.ClientStateManager;

import java.awt.*;

/*
 * This is the ClientState
 * It contains all the function for each ClientState class
 * These are more for the GUI then the game logic
 */
public interface ClientState {
    void enter();
    void exit();
    void onClick(Point panelPoint);//this is for when the player clicks left-click on the mouse button
    boolean handleLine(String line); //this returns true if the line given is a command in that phase. otherwise, it returns false.
    void paint(Graphics g);//this is for drawing components to the panel
}
