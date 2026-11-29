package net;

import game.GameComponents.GameRules;
import ui.ClientWindow;

import javax.swing.*;


//starting point for the Client
public class ClientMain {
    void main() {
        SwingUtilities.invokeLater(() -> new ClientWindow().setVisible(true));
    }
}
