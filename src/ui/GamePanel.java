package ui;


import game.GameComponents.GameRules;
import net.ClientConnection;
import ui.ClientStateManager.ClientStateMachine;

import javax.swing.*;

import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

/*
 * this is the Client GUI itself. This GUI contains everything from the boards, Game Over screen, all the buttons, and more
 * The ClientStateMachine tells the GamePanel how to change but the GamePanel actual shows the changes
 */
public class GamePanel extends JPanel{
    //used for sending messages to the server
    private static final String[] SHIP_NAMES = {
            "Carrier", "BattleShip", "Destroyer", "Submarine", "PatrolBoat"
    };

    //used for displaying on GUI
    private static final String[] SHIP_LABELS = {
            "Carrier", "BattleShip", "Destroyer", "Submarine", "Patrol Boat"
    };

    //all the components for the UI
    private final JButton disconnect = new ColorButton("Disconnect", GameRules.BUTTON_COLOR);
    private final JButton gameOverButton = new ColorButton("Disconnect", GameRules.BUTTON_COLOR);
    private final JLabel serverLabel = title("Server");
    private final JLabel shipsLabel = title("Ships");
    private final JLabel attacksLabel = title("Attacks");
    private final JLabel chatLabel = title("Chat");
    private final JTextArea serverText = messageArea();
    private final JTextArea chatText = messageArea();
    private final JScrollPane serverScroll = scroll(serverText);
    private final JScrollPane chatScroll = scroll(chatText);
    public final BoardPanel ships = new BoardPanel();
    public final BoardPanel attacks = new BoardPanel();
    private final ColorButton[] shipButtons = new ColorButton[SHIP_NAMES.length];
    private final ColorButton clearButton = new ColorButton("Clear", GameRules.BUTTON_COLOR);
    private final ColorButton shipsPlaced = new ColorButton("Ships Placed", GameRules.PLACED_BUTTON_COLOR);
    private final ColorButton sendChatButton = new ColorButton("Send", GameRules.BUTTON_COLOR);
    private final ChatField chatField = new ChatField("Type message here");

    public ClientConnection connection;//used for communicating with server
    private final ClientStateMachine states = new ClientStateMachine();
    public Point mousePoint;//mouse position
    public boolean showSetupButtons;
    private boolean watchingMouse;

    //legend for when the players start shooting
    private final LegendPanel legend = new LegendPanel();
    public boolean showPlayLegend;

    //Game over boolean
    private boolean showGameOver;

    //connection UI
    private boolean showConnect;

    //The current socket's number. openConnection and returnToConnect both increase it.
    private int connectionGeneration;

    //mouse listener to get mouse position
    private final AWTEventListener mouseWatcher = event -> {
        if(!(event instanceof MouseEvent mouse)) {
            return;
        }

        int id = mouse.getID();

        if(id != MouseEvent.MOUSE_MOVED && id != MouseEvent.MOUSE_DRAGGED && id != MouseEvent.MOUSE_PRESSED) {
            return;
        }

        //Ignore the event unless it happened on this panel or one of its children.
        if(!SwingUtilities.isDescendingFrom(mouse.getComponent(), this)) {
            return;
        }

        //converts the point into the panel's coordinates
        mousePoint = SwingUtilities.convertPoint(mouse.getComponent(), mouse.getPoint(), this);

        if(id == MouseEvent.MOUSE_PRESSED && mouse.getButton() == GameRules.MOUSE_BUTTON && !isOnButton(mousePoint)) {
            states.onClick(mousePoint);
        }
        repaint();
    };


    //creates the components in the panel
    public GamePanel() {
        states.panel = this;
        setLayout(null);
        setBackground(GameRules.BACKGROUND_COLOR);

        //adds a mouselistener to each of these components
        MouseMotionAdapter trackMouse = new MouseMotionAdapter() {};
        addMouseMotionListener(trackMouse);
        serverLabel.addMouseMotionListener(trackMouse);
        shipsLabel.addMouseMotionListener(trackMouse);
        attacksLabel.addMouseMotionListener(trackMouse);
        chatLabel.addMouseMotionListener(trackMouse);

        disconnect.addActionListener(event -> returnToConnect());

        gameOverButton.setVisible(false);
        gameOverButton.addActionListener(event -> returnToConnect());

        add(gameOverButton);
        add(disconnect);
        add(serverLabel);
        add(shipsLabel);
        add(attacksLabel);
        add(chatLabel);
        add(serverScroll);
        //add chat functionality
        add(chatScroll);
        sendChatButton.setVisible(false);
        sendChatButton.addActionListener(event -> sendChat());
        chatField.setVisible(false);
        chatField.addActionListener(event -> sendChat());

        add(sendChatButton);
        add(chatField);
        add(ships);
        add(attacks);

        //adds legend
        legend.setVisible(false);
        add(legend);

        //adds all the ship buttons
        for (int i = 0; i < SHIP_NAMES.length; i++) {
            String name = SHIP_NAMES[i];
            ColorButton button = new ColorButton(SHIP_LABELS[i], GameRules.BUTTON_COLOR);
            button.setVisible(false);
            button.addActionListener(event -> states.placeShipClientState.onShipButton(name));
            shipButtons[i] = button;
            add(button);
        }

        //these buttons start off a false because they are activated after certain conditions
        clearButton.setVisible(false);
        clearButton.addActionListener(event -> states.placeShipClientState.onClear());
        add(clearButton);
        shipsPlaced.setVisible(false);
        shipsPlaced.addActionListener(event -> states.placeShipClientState.onShipsPlaced());        add(shipsPlaced);

        //sets the keyboard inputs(R for rotate0
        InputMapBindings();

        //the player picks a name and a server before any socket opens
        states.changeState(states.connectClientState);
    }

    //R rotates a ship for the whole window. Skip that while the player is typing in a text field
    @Override
    protected boolean processKeyBinding(KeyStroke ks, KeyEvent e, int condition, boolean pressed) {
        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focus instanceof JTextField) {
            return false;
        }
        return super.processKeyBinding(ks, e, condition, pressed);
    }

    private void InputMapBindings() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "rotate");//adds r as a button

        //makes pressing r do something. In this case, rotate the ship
        getActionMap().put("rotate", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                states.placeShipClientState.rotate();
            }
        });
    }

    //turns on the ability to find the cursors position on the JPanel
    @Override
    public void addNotify() {
        super.addNotify();
        if (!watchingMouse) {
            Toolkit.getDefaultToolkit().addAWTEventListener(mouseWatcher, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
            watchingMouse = true;
        }
    }

    //turns off the ability to find the cursors position on the JPanel
    @Override
    public void removeNotify() {
        if (watchingMouse) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(mouseWatcher);
            watchingMouse = false;
        }
        super.removeNotify();
    }


    @Override
    public void paint(Graphics g) {
        super.paint(g);
        states.paint(g);
    }


    // Swing calls this on resize and on revalidate. It sets positions and then paint function draws them.
    // The connect to server screen and the game-over screen return before the main layout allowing them to be displayer
    @Override
    public void doLayout() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        if (showConnect) {
            states.connectClientState.layout();
            return;
        }

        // Place and size the game-over Disconnect button. GameOverClientState.paint draws the words for the button.
        if (showGameOver) {
            Rectangle button = gameOverButtonBounds();
            gameOverButton.setBounds(button);
            int size = Math.max(1, (int) (button.height * 0.55));
            Font font = new Font(GameRules.FONT, Font.PLAIN, size);
            while (size > 1) {
                FontMetrics metrics = gameOverButton.getFontMetrics(font);
                if (metrics.stringWidth(gameOverButton.getText()) <= button.width - 10) {
                    break;
                }
                size--;
                font = new Font(GameRules.FONT, Font.PLAIN, size);
            }
            gameOverButton.setFont(font);
            return;
        }

        //The code below sets the hight and width of everything in the game panel.
        double boardW = BoardPanel.widthInCells();
        double shipsX = GameRules.SIDE_CELLS + GameRules.GAP_CELLS;
        double attacksX = shipsX + boardW + GameRules.GAP_CELLS;
        double chatX = attacksX + boardW + GameRules.GAP_CELLS;
        double designW = chatX + GameRules.SIDE_CELLS;

        double headerY = GameRules.BUTTON_H_CELLS +  GameRules.AFTER_BUTTON_CELLS;
        double columnY = headerY + GameRules.HEADER_CELLS + GameRules.AFTER_HEADER_CELLS;
        double cellY = columnY + GameRules.COLUMN_LABEL_CELLS;
        double boardsBottom = columnY + BoardPanel.heightInCells();

        double designH = boardsBottom;

        if (showSetupButtons) {
            designH += GameRules.AFTER_BOARD_CELLS + GameRules.SETUP_BUTTON_H_CELLS;
        }
        if (showPlayLegend) {
            designH += GameRules.AFTER_BOARD_CELLS + GameRules.LEGEND_H_CELLS;
        }

        double cellPx = Math.min(getWidth() / designW, getHeight() / designH);

        double offsetX = (getWidth() - designW * cellPx) / 2.0;
        double offsetY = (getHeight() - designH * cellPx) / 2.0;

        //after getting all the calculations, then all the components of the panel is placed
        place(disconnect, 0, 0, GameRules.BUTTON_W_CELLS, GameRules.BUTTON_H_CELLS, cellPx, offsetX, offsetY);
        place(shipsPlaced, designW - GameRules.SHIPS_PLACED_W_CELLS, 0,
                GameRules.SHIPS_PLACED_W_CELLS, GameRules.BUTTON_H_CELLS, cellPx, offsetX, offsetY);
        place(serverLabel, 0, headerY, GameRules.SIDE_CELLS, GameRules.HEADER_CELLS, cellPx, offsetX, offsetY);
        place(shipsLabel, shipsX + GameRules.ROW_LABEL_CELLS, headerY,
                GameRules.BOARD_SIZE, GameRules.HEADER_CELLS, cellPx, offsetX, offsetY);
        place(attacksLabel, attacksX + GameRules.ROW_LABEL_CELLS, headerY,
                GameRules.BOARD_SIZE, GameRules.HEADER_CELLS, cellPx, offsetX, offsetY);
        place(chatLabel, chatX, headerY, GameRules.SIDE_CELLS, GameRules.HEADER_CELLS, cellPx, offsetX, offsetY);
        place(serverScroll, 0, cellY, GameRules.SIDE_CELLS, GameRules.BOARD_SIZE, cellPx, offsetX, offsetY);
        place(ships, shipsX, columnY, boardW, BoardPanel.heightInCells(), cellPx, offsetX, offsetY);
        place(attacks, attacksX, columnY, boardW, BoardPanel.heightInCells(), cellPx, offsetX, offsetY);

        double chatInputH = 1.4;
        double chatButtonH = GameRules.BUTTON_H_CELLS;
        double chatGap = 0.15;
        double chatHistoryH = GameRules.BOARD_SIZE - chatInputH - chatButtonH - chatGap * 2;
        double chatButtonY = cellY + chatHistoryH + chatGap;
        double chatInputY = chatButtonY + chatButtonH + chatGap;
        place(chatScroll, chatX, cellY, GameRules.SIDE_CELLS, chatHistoryH, cellPx, offsetX, offsetY);
        place(sendChatButton, chatX, chatButtonY, GameRules.SIDE_CELLS, chatButtonH, cellPx, offsetX, offsetY);
        place(chatField, chatX, chatInputY, GameRules.SIDE_CELLS, chatInputH, cellPx, offsetX, offsetY);

        //location and setting up of the buttons
        double buttonsY =  boardsBottom + GameRules.AFTER_BOARD_CELLS;
        double gap = GameRules.SETUP_BUTTON_GAP_CELLS;
        double buttonW = (designW - gap * 5) / 6.0;
        //places each button with a gap
        for (int i = 0; i < shipButtons.length; i++) {
            place(shipButtons[i], i * (buttonW + gap), buttonsY, buttonW,
                    GameRules.SETUP_BUTTON_H_CELLS, cellPx, offsetX, offsetY);
        }
        place(clearButton, 5 * (buttonW + gap), buttonsY, buttonW,
                GameRules.SETUP_BUTTON_H_CELLS, cellPx, offsetX, offsetY);

        //places legend
        if (showPlayLegend) {
            double legendY = boardsBottom + GameRules.AFTER_BOARD_CELLS;
            double legendW = boardW + GameRules.GAP_CELLS + boardW;
            place(legend, shipsX, legendY, legendW, GameRules.LEGEND_H_CELLS, cellPx, offsetX, offsetY);
        }

        //set the size of title, button, and message text size and Fonts
        float titleSize = (float) (GameRules.HEADER_CELLS * cellPx * 0.55);
        float messageSize = (float) (cellPx * 0.32);
        Font titles = new Font(GameRules.FONT, Font.PLAIN, Math.max(1, Math.round(titleSize)));
        serverLabel.setFont(titles);
        shipsLabel.setFont(titles);
        attacksLabel.setFont(titles);
        chatLabel.setFont(titles);
        fit(disconnect, GameRules.BUTTON_H_CELLS, cellPx);
        fit(shipsPlaced, GameRules.BUTTON_H_CELLS, cellPx);
        for (ColorButton button : shipButtons) {
            fit(button, GameRules.SETUP_BUTTON_H_CELLS, cellPx);
        }
        fit(clearButton, GameRules.SETUP_BUTTON_H_CELLS, cellPx);
        Font messages = new Font(GameRules.FONT, Font.PLAIN, Math.max(1, Math.round(messageSize)));
        serverText.setFont(messages);
        fit(sendChatButton, chatButtonH, cellPx);
        chatField.setFont(messages);

    }

    //set each component in the position described above in doLayout
    private void place(Component component, double x, double y, double w, double h, double cellPx, double offsetX, double offsetY) {
        int left = (int) Math.round(offsetX + x * cellPx);
        int top = (int) Math.round(offsetY + y * cellPx);
        int right = (int) Math.round(offsetX + (x + w) * cellPx);
        int bottom = (int) Math.round(offsetY + (y + h) * cellPx);
        component.setBounds(left, top, Math.max(1, right - left), Math.max(1, bottom - top));
    }

    //this sets the size of the fonts for the Buttons
    private void fit(JButton button, double heightCells, double cellPx) {
        int size = Math.max(1, (int) Math.round(heightCells * cellPx * 0.55));
        Font font = new Font(GameRules.FONT, Font.PLAIN, size);

        //This reduces the size of the text until it can fit onto the button
        while(size > 1) {
            FontMetrics metrics = button.getFontMetrics(font);
            if(metrics.stringWidth(button.getText()) <= button.getWidth() - 10) {
                break;
            }

            size--;
            font = new Font(GameRules.FONT, Font.PLAIN, size);
        }
        button.setFont(font);
    }

    //this give the server information into a function that reads the server commands. Igonre the message if the socket number is not the connectionGeneration number
    private void onServerLine(String line, int generation) {
        SwingUtilities.invokeLater(() -> {
            if (generation != connectionGeneration) {
                return;
            }
            handleServerLine(line);
        });
    }

    //reads the server commands
    private void handleServerLine(String line) {
        //allows players to comunicate with each other
        if (line.startsWith("CHAT ")) {
            appendChat(line.substring(5));
            return;
        }
        if (line.equals("RETURN")) {
            returnToConnectScreen();
            return;
        }
        if (states.handleLine(line)) {
            return;
        }
        if (line.equals("BYE")) {
            if (!showConnect) {
                states.changeState(states.gameOverClientState);
            }
            return;
        }
        if (line.startsWith("SEND ")) {
            appendServer(line.substring(5));
            return;
        }
        if (line.startsWith("ASK ")) {
            appendServer(line.substring(4));
            return;
        }
        appendServer(line);
    }


    //sets buttons visible or not visible
    public void setSetupButtonsVisible(boolean visible) {
        for (ColorButton button : shipButtons) {
            button.setVisible(visible);
        }
        clearButton.setVisible(visible);
        shipsPlaced.setVisible(visible);
    }

    //this function shows or hides the set-up mode GUI(placing ships)
    public void setSetupMode(boolean showing) {
        showSetupButtons = showing;
        setSetupButtonsVisible(showing);
        revalidate();
        repaint();
    }

    //this shows or hides the legend when the players start shooting on the attack baord
    public void setPlayLegend(boolean showing) {
        showPlayLegend = showing;
        legend.setVisible(showing);
        revalidate();
        repaint();
    }

    //sets the ship button to that color
    public void setShipButtonFill(String name, Color fill) {
        for (int i = 0; i < SHIP_NAMES.length; i++) {
            if (SHIP_NAMES[i].equals(name)) {
                shipButtons[i].setFill(fill);
                return;
            }
        }
    }

    //resets the color to the original color from GameRules
    public void resetShipButtonFills() {
        for (ColorButton button : shipButtons) {
            button.setFill(GameRules.BUTTON_COLOR);
        }
    }

    //Colors the Ships Placed button.
    public void setShipsPlacedFill(Color fill) {
        shipsPlaced.setFill(fill);
    }

    //checks if a button has been clicked
    private boolean isOnButton(Point panelPoint) {
        for (Component component : getComponents()) {
            if (!component.isVisible() || !component.getBounds().contains(panelPoint)) {
                continue;
            }
            if (component instanceof JButton || component instanceof JTextField) {
                return true;
            }
        }
        return false;
    }

    //adds one line to the server box on the GUI so you can see what the server has said
    public void appendServer(String text) {
        serverText.append(text + "\n");
        serverText.setCaretPosition(serverText.getDocument().getLength());
    }

    //adds one line to the chat box
    private void appendChat(String text) {
        chatText.append(text + "\n");
        chatText.setCaretPosition(chatText.getDocument().getLength());
    }

    //Sends the typed message. The chat box updates only when the server sends it back.
    private void sendChat() {
        if (connection == null || !chatField.isVisible()) {
            return;
        }
        String text = chatField.getText().replace("\r\n", " ").replace("\n", " ").replace("\r", " ").trim();
        if (text.isEmpty()) {
            return;
        }
        if (text.length() > GameRules.MAX_CHAT_LENGTH) {
            text = text.substring(0, GameRules.MAX_CHAT_LENGTH);
        }
        connection.send("CHAT " + text);
        chatField.setText("");
    }

    public void setChatInputVisible(boolean visible) {
        sendChatButton.setVisible(visible);
        chatField.setVisible(visible);
        revalidate();
        repaint();
    }

    //set all components to false for game over screen
    public void setGameOverMode(boolean showing) {
        setChatInputVisible(false);
        showGameOver = showing;
        disconnect.setVisible(!showing);
        gameOverButton.setVisible(showing);
        serverLabel.setVisible(!showing);
        shipsLabel.setVisible(!showing);
        attacksLabel.setVisible(!showing);
        chatLabel.setVisible(!showing);
        serverScroll.setVisible(!showing);
        chatScroll.setVisible(!showing);
        ships.setVisible(!showing);
        attacks.setVisible(!showing);
        if (showing) {
            setSetupMode(false);
            setPlayLegend(false);
        }
        revalidate();
        repaint();
    }

    //hides the boards, chat, server log, and Disconnect while the connect to server GUI is up
    public void setConnectMode(boolean showing) {
        setChatInputVisible(false);
        showConnect = showing;
        disconnect.setVisible(!showing);
        serverLabel.setVisible(!showing);
        shipsLabel.setVisible(!showing);
        attacksLabel.setVisible(!showing);
        chatLabel.setVisible(!showing);
        serverScroll.setVisible(!showing);
        chatScroll.setVisible(!showing);
        ships.setVisible(!showing);
        attacks.setVisible(!showing);
        if (showing) {
            setSetupMode(false);
            setPlayLegend(false);
        }
        revalidate();
        repaint();
    }

    // Connects to the server with a new socket.
    // generation is this socket's number. onServerLine() handles a line only while that number still matches connectionGeneration, so a line from an older socket is ignored.
    public void openConnection(String host) throws IOException {
        int generation = connectionGeneration + 1;
        connectionGeneration++;
        connection = new ClientConnection(host, line -> onServerLine(line, generation));
    }

    //This function allows disconnect to leave the window open and returns to the connect screen
    private void returnToConnect() {
        connectionGeneration++;
        ClientConnection old = connection;
        connection = null;
        if (old != null) {
            old.close();
        }
        resetMatch();
        states.changeState(states.connectClientState);
    }

    //Game Over timer and the Stop Server message both come through here
    //returns the player to the connect to server screen
    public void returnToConnectScreen() {
        if (showConnect) {
            return;
        }
        returnToConnect();
    }

    //wipes the previous match so the next server starts on empty boards
    private void resetMatch() {
        chatField.setText("");
        serverText.setText("");
        chatText.setText("");
        ships.clearForNewMatch();
        attacks.clearForNewMatch();
        resetShipButtonFills();
        setShipsPlacedFill(GameRules.PLACED_BUTTON_COLOR);
        states.placeShipClientState.prepareForNewMatch();
    }


    //The functions below set up different components for the Panel
    private JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.BLACK);
        return label;
    }

    private JTextArea messageArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(GameRules.MESSAGE_COLOR);
        area.setForeground(Color.BLACK);
        area.setMargin(new Insets(8, 8, 8, 8));
        return area;
    }
    private JScrollPane scroll(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(GameRules.MESSAGE_COLOR);
        return scroll;
    }

    //this just creates every button with a certain color
    private class ColorButton extends JButton {
        private Color fill;
        ColorButton(String text, Color fill) {
            super(text);
            this.fill = fill;
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin(new Insets(0, 2, 0, 2));
            setUI(new BasicButtonUI());
        }
        void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }
        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(fill);
            g.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }

    //legend class. Creates the legend with the corresponding components
    // Draws the ship, hit, and miss key under the boards during shooting.
    private class LegendPanel extends JPanel {
        LegendPanel() {
            setOpaque(true);
            setBackground(GameRules.BACKGROUND_COLOR);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int fontSize = Math.max(1, (int) (getHeight() * 0.42));
            int box = Math.max(4, (int) (getHeight() * 0.55));
            int gap = Math.max(4, box / 2);
            int textGap = Math.max(2, box / 5);
            g2.setFont(new Font(GameRules.FONT, Font.PLAIN, fontSize));
            FontMetrics metrics = g2.getFontMetrics();

            String shipText = "-> ship";
            String hitText = "-> hit";
            String missText = "-> Miss";

            //math to set up legend
            //this is done so that the legend can shrink and grow like the other components when the window shrinks and grows
            int shipW = box + textGap + metrics.stringWidth(shipText);
            int hitW = box + textGap + metrics.stringWidth(hitText);
            int missW = box + textGap + metrics.stringWidth(missText);
            int total = shipW + gap + hitW + gap + missW;

            while (fontSize > 1 && total > getWidth() - 4) {
                fontSize--;
                box = Math.max(4, (int) (getHeight() * 0.55));
                gap = Math.max(4, box / 2);
                textGap = Math.max(2, box / 5);
                g2.setFont(new Font(GameRules.FONT, Font.PLAIN, fontSize));
                metrics = g2.getFontMetrics();
                shipW = box + textGap + metrics.stringWidth(shipText);
                hitW = box + textGap + metrics.stringWidth(hitText);
                missW = box + textGap + metrics.stringWidth(missText);
                total = shipW + gap + hitW + gap + missW;
            }

            int x = (getWidth() - total) / 2;
            int y = (getHeight() - box) / 2;
            int textY = y + (box + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.setColor(GameRules.FONT_COLOR);

            g2.setColor(GameRules.SHIP_COLOR);
            g2.fillRect(x, y, box, box);
            g2.setColor(GameRules.FONT_COLOR);
            g2.drawString(shipText, x + box + textGap, textY);
            x += shipW + gap;

            g2.setColor(GameRules.HIT_COLOR);
            g2.fillRect(x, y, box, box);
            g2.setColor(GameRules.FONT_COLOR);
            g2.drawString(hitText, x + box + textGap, textY);
            x += hitW + gap;

            g2.drawRect(x, y, box - 1, box - 1);
            int pad = Math.max(2, box / 6);
            g2.drawOval(x + pad, y + pad, box - pad * 2, box - pad * 2);
            g2.drawString(missText, x + box + textGap, textY);
            g2.dispose();
        }
    }

    //game over button
    public Rectangle gameOverButtonBounds() {
        int buttonW = Math.max(1, (int) (getWidth() * 0.16));
        int buttonH = Math.max(1, (int) (getHeight() * 0.07));
        int buttonX = (getWidth() - buttonW) / 2;
        int buttonY = (int) (getHeight() * 0.68);
        return new Rectangle(buttonX, buttonY, buttonW, buttonH);
    }

    //This chat field is used for communicating between the 2 players
    private class ChatField extends JTextField {
        private final String hint;

        ChatField(String hint) {
            this.hint = hint;
            setOpaque(true);
            setBackground(GameRules.MESSAGE_COLOR);
            setForeground(GameRules.FONT_COLOR);
            setCaretColor(GameRules.FONT_COLOR);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.BLACK),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)
            ));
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

}

