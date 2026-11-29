package ui;

import game.GameComponents.GameRules;
import game.StateMachine.StateMachine;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

//sets up the server window
//This windows shows what players have connected onto the server and can close the server
public class ServerWindow extends JFrame {
    private final ServerPanel panel;

    public ServerWindow(StateMachine stateMachine) {
        super("Server");
        panel = new ServerPanel(stateMachine);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setContentPane(panel);
        setSize(720, 480);
        setMinimumSize(new Dimension(560, 380));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                stateMachine.requestStop();
            }
        });
    }

    public void setPlayerName(int playerIndex, String name) {
        SwingUtilities.invokeLater(() -> panel.setPlayerName(playerIndex, name));
    }

    public void clearPlayerName(int playerIndex) {
        SwingUtilities.invokeLater(() -> panel.clearPlayerName(playerIndex));
    }

    //sets up the Jpanel for the server window with their components. This isn't in a separate file because it's only used in this file
    private static class ServerPanel extends JPanel {
        private final JLabel title = new JLabel("Server Active", SwingConstants.CENTER);
        private final JLabel player1Name = nameRow("Player 1 name:");
        private final JLabel player2Name = nameRow("Player 2 name:");
        private final StopButton stopButton = new StopButton("Stop Server");

        ServerPanel(StateMachine stateMachine) {
            setLayout(null);
            setBackground(GameRules.BACKGROUND_COLOR);
            title.setForeground(GameRules.FONT_COLOR);
            stopButton.addActionListener(event -> stateMachine.requestStop());
            add(title);
            add(player1Name);
            add(player2Name);
            add(stopButton);
        }

        void setPlayerName(int playerIndex, String name) {
            nameLabel(playerIndex).setText(name);
            revalidate();
            repaint();
        }

        void clearPlayerName(int playerIndex) {
            String text = playerIndex == 0 ? "Player 1 name:" : "Player 2 name:";
            nameLabel(playerIndex).setText(text);
            revalidate();
            repaint();
        }

        private JLabel nameLabel(int playerIndex) {
            if (playerIndex == 0) {
                return player1Name;
            }
            return player2Name;
        }

        //sets up the layout for the GUI
        @Override
        public void doLayout() {
            if (getWidth() <= 0 || getHeight() <= 0) {
                return;
            }
            double designW = 20;
            double designH = 14;
            double cell = Math.min(getWidth() / designW, getHeight() / designH);
            double offsetX = (getWidth() - designW * cell) / 2.0;
            double offsetY = (getHeight() - designH * cell) / 2.0;
            place(title, 0, 1.0, designW, 1.3, cell, offsetX, offsetY);
            place(player1Name, 2.2, 3.4, 15.6, 1.7, cell, offsetX, offsetY);
            place(player2Name, 2.2, 5.8, 15.6, 1.7, cell, offsetX, offsetY);
            place(stopButton, 6.8, 8.8, 6.4, 1.7, cell, offsetX, offsetY);
            fitCenter(title, 0.65);
            fitLeft(player1Name);
            fitLeft(player2Name);
            fitButton(stopButton);
        }

        //places component. Grows and shrinks the components based on the window size
        private void place(Component component, double x, double y, double w, double h, double cell, double offsetX, double offsetY) {
            int left = (int) Math.round(offsetX + x * cell);
            int top = (int) Math.round(offsetY + y * cell);
            int right = (int) Math.round(offsetX + (x + w) * cell);
            int bottom = (int) Math.round(offsetY + (y + h) * cell);
            component.setBounds(left, top, Math.max(1, right - left), Math.max(1, bottom - top));
        }

        // place() sets the bounds. These three pick a font that fits inside those bounds.
        // Each one starts from the control's height, then shrinks until the text fits the width.
        // doLayout runs again on resize, so a larger window starts from a larger font        //this function is for the title: Server Active
        private void fitCenter(JLabel label, double heightPortion) {
            int size = Math.max(1, (int) (label.getHeight() * heightPortion));
            Font font = new Font(GameRules.FONT, Font.PLAIN, size);
            while (size > 1 && label.getFontMetrics(font).stringWidth(label.getText()) > label.getWidth() - 8) {
                size--;
                font = new Font(GameRules.FONT, Font.PLAIN, size);
            }
            label.setFont(font);
        }

        //this is for the 2 player labels
        private void fitLeft(JLabel label) {
            int pad = Math.max(8, label.getHeight() / 6);
            label.setBorder(BorderFactory.createEmptyBorder(0, pad, 0, pad));
            int size = Math.max(1, (int) (label.getHeight() * 0.42));
            Font font = new Font(GameRules.FONT, Font.PLAIN, size);
            int maxWidth = label.getWidth() - pad * 2;
            while (size > 1 && label.getFontMetrics(font).stringWidth(label.getText()) > maxWidth) {
                size--;
                font = new Font(GameRules.FONT, Font.PLAIN, size);
            }
            label.setFont(font);
        }

        //this is for the Stop Server button
        private void fitButton(JButton button) {
            int size = Math.max(1, (int) (button.getHeight() * 0.42));
            Font font = new Font(GameRules.FONT, Font.PLAIN, size);
            while (size > 1 && button.getFontMetrics(font).stringWidth(button.getText()) > button.getWidth() - 10) {
                size--;
                font = new Font(GameRules.FONT, Font.PLAIN, size);
            }
            button.setFont(font);
        }

        //this returns a JLabel for the 2 Player name labels
        private JLabel nameRow(String text) {
            JLabel label = new JLabel(text, SwingConstants.LEFT);
            label.setOpaque(true);
            label.setBackground(GameRules.MESSAGE_COLOR);
            label.setForeground(GameRules.FONT_COLOR);
            return label;
        }

        //this is the Stop Button class. It creates and draws the Stop button onto the GUI
        private class StopButton extends JButton {
            StopButton(String text) {
                super(text);
                setForeground(Color.WHITE);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setMargin(new Insets(0, 2, 0, 2));
                setUI(new BasicButtonUI());
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(GameRules.BUTTON_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        }
    }
}