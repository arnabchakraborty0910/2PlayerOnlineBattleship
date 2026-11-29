package ui.ClientStateManager;
import game.GameComponents.GameRules;
import ui.GamePanel;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.io.IOException;
import java.awt.*;


/*
 * This is the ConnectClientState
 * This creates the GUI that allows the player to connect to the server
 * This was made so that one person can join another person and play the game on 2 different computers as long as they know the servers IP address.
 */
public class ConnectClientState implements ClientState{
    ClientStateMachine clientStateMachine;
    private GamePanel panel;
    private JLabel title;
    private JLabel message;
    private HintField nameField;
    private HintField addressField;
    private ConnectButton connectButton;
    private ConnectButton closeButton;
    private boolean connecting;
    public ConnectClientState(ClientStateMachine clientStateMachine) {
        this.clientStateMachine = clientStateMachine;
    }
    @Override
    public void enter() {
        panel = clientStateMachine.panel;
        buildScreen();
        panel.setConnectMode(true);
    }

    @Override
    public void exit() {
        panel.remove(title);
        panel.remove(message);
        panel.remove(nameField);
        panel.remove(addressField);
        panel.remove(connectButton);
        panel.remove(closeButton);
        title = null;
        message = null;
        nameField = null;
        addressField = null;
        connectButton = null;
        closeButton = null;
        connecting = false;
        panel.setConnectMode(false);
    }

    @Override
    public void onClick(Point panelPoint) {

    }

    @Override
    public boolean handleLine(String line) {
        return false;
    }

    @Override
    public void paint(Graphics g) {

    }

    //called from GamePanel.doLayout so these controls scale with the window
    public void layout() {
        if (nameField == null || panel.getWidth() <= 0 || panel.getHeight() <= 0) {
            return;
        }
        double designW = 20;
        double designH = 16;
        double cell = Math.min(panel.getWidth() / designW, panel.getHeight() / designH);
        double offsetX = (panel.getWidth() - designW * cell) / 2.0;
        double offsetY = (panel.getHeight() - designH * cell) / 2.0;
        double fieldW = 13;
        double fieldH = 1.6;
        double fieldX = (designW - fieldW) / 2.0;
        double buttonW = 6.5;
        double buttonH = 1.6;
        double buttonX = (designW - buttonW) / 2.0;
        place(title, 0, 1.0, designW, 1.3, cell, offsetX, offsetY);
        place(message, fieldX, 3.0, fieldW, 0.9, cell, offsetX, offsetY);
        place(nameField, fieldX, 4.0, fieldW, fieldH, cell, offsetX, offsetY);
        place(addressField, fieldX, 6.3, fieldW, fieldH, cell, offsetX, offsetY);
        place(connectButton, buttonX, 9.0, buttonW, buttonH, cell, offsetX, offsetY);
        place(closeButton, buttonX, 11.0, buttonW, buttonH, cell, offsetX, offsetY);
        int titleSize = Math.max(1, (int) (title.getHeight() * 0.7));
        title.setFont(new Font(GameRules.FONT, Font.PLAIN, titleSize));
        fitLabel(message);
        int fieldSize = Math.max(1, (int) (nameField.getHeight() * 0.45));
        Font fieldFont = new Font(GameRules.FONT, Font.PLAIN, fieldSize);
        nameField.setFont(fieldFont);
        addressField.setFont(fieldFont);
        Font buttonFont = fittedFont("Close window", connectButton);
        connectButton.setFont(buttonFont);
        closeButton.setFont(buttonFont);
    }

    private void buildScreen() {
        title = new JLabel("Connect to server", SwingConstants.CENTER);
        title.setForeground(GameRules.FONT_COLOR);
        message = new JLabel("", SwingConstants.CENTER);
        message.setForeground(GameRules.FONT_COLOR);
        nameField = new HintField("Player name:");
        addressField = new HintField("Server Address:");
        connectButton = new ConnectButton("Connect");
        connectButton.addActionListener(event -> onConnect());
        closeButton = new ConnectButton("Close window");
        closeButton.addActionListener(event -> System.exit(0));
        panel.add(title);
        panel.add(message);
        panel.add(nameField);
        panel.add(addressField);
        panel.add(connectButton);
        panel.add(closeButton);
    }

    //this runs when the button connectButton is pressed. It check to see if it can connect to the server
    //It also sees if the player has a name. If they do, they allow the player to connect. Otherwise, a text appear that says Please enter a name
    private void onConnect() {
        if (connecting) {
            return;
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Please enter a name");
            return;
        }
        String host = addressField.getText().trim();
        if (host.isEmpty()) {
            host = "localhost";
        }
        connecting = true;
        connectButton.setEnabled(false);
        String hostToUse = host;
        Thread connect = new Thread(() -> {
            try {
                panel.openConnection(hostToUse);
                panel.connection.send("NAME " + name);
                SwingUtilities.invokeLater(() -> clientStateMachine.changeState(clientStateMachine.waitingForOtherPlayerClientState));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    showMessage("couldnt connect to the server");
                    connecting = false;
                    connectButton.setEnabled(true);
                });
            }
        });
        connect.start();
    }

    //one line above the player name. The next Connect click is what changes it
    private void showMessage(String text) {
        message.setText(text);
        panel.revalidate();
        panel.repaint();
    }

    //places components in a certain position
    private void place(Component component, double x, double y, double w, double h,
                       double cell, double offsetX, double offsetY) {
        int left = (int) Math.round(offsetX + x * cell);
        int top = (int) Math.round(offsetY + y * cell);
        int right = (int) Math.round(offsetX + (x + w) * cell);
        int bottom = (int) Math.round(offsetY + (y + h) * cell);
        component.setBounds(left, top, Math.max(1, right - left), Math.max(1, bottom - top));
    }

    //these 2 methods fit the label and font size so they scale correctly with the window size
    private void fitLabel(JLabel label) {
        int size = Math.max(1, (int) (label.getHeight() * 0.75));
        Font font = new Font(GameRules.FONT, Font.PLAIN, size);
        while (size > 1 && label.getFontMetrics(font).stringWidth(label.getText()) > label.getWidth() - 8) {
            size--;
            font = new Font(GameRules.FONT, Font.PLAIN, size);
        }
        label.setFont(font);
    }
    private Font fittedFont(String text, JButton button) {
        int size = Math.max(1, (int) (button.getHeight() * 0.45));
        Font font = new Font(GameRules.FONT, Font.PLAIN, size);
        while (size > 1 && button.getFontMetrics(font).stringWidth(text) > button.getWidth() - 10) {
            size--;
            font = new Font(GameRules.FONT, Font.PLAIN, size);
        }
        return font;
    }

    //gray box whose hint shows only while the player has not typed
    private class HintField extends JTextField {
        private final String hint;
        HintField(String hint) {
            this.hint = hint;
            setOpaque(true);
            setBackground(GameRules.MESSAGE_COLOR);
            setForeground(GameRules.FONT_COLOR);
            setCaretColor(GameRules.FONT_COLOR);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics metrics = g2.getFontMetrics();
            int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.drawString(hint, getInsets().left, y);
            g2.dispose();
        }
    }

    //This class is the ConnectButton class
    //It makes the ConnectButton so that it can be used in this class. Only this class uses this class so I didn't put it into another file.
    private class ConnectButton extends JButton {
        ConnectButton(String text) {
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
