package com.goplayer.sgfviewer.ui;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.ui.GoBoardPanel;

import javax.swing.*;
import java.awt.*;

/**
 * ControlPanel provides game information display and navigation controls.
 * It displays player information, game metadata, and provides buttons to navigate through game moves.
 */
public class ControlPanel extends JPanel {
    private GameStateController controller;
    private GoBoardPanel boardPanel;
    
    // UI Components
    private JLabel blackPlayerLabel;
    private JLabel whitePlayerLabel; 
    private JLabel komiLabel;
    private JLabel resultLabel;
    private JLabel currentMoveLabel;
    private JButton firstButton;
    private JButton previousButton;
    private JButton nextButton;
    private JButton lastButton;

    /**
     * Constructor for ControlPanel.
     * Initializes the control panel with the given game state controller.
     * 
     * @param controller The GameStateController to coordinate with
     */
    public ControlPanel(GameStateController controller, GoBoardPanel boardPanel) {
        this.controller = controller;
        this.boardPanel = boardPanel;
        setupUI();
        setupListeners();
        refresh();
    }

    /**
     * Constructor for ControlPanel (backward compatibility).
     * Initializes the control panel with the given game state controller.
     *
     * @param controller The GameStateController to coordinate with
     */
    public ControlPanel(GameStateController controller) {
        this(controller, null);
    }

    /**
     * Sets the game state controller for this control panel.
     *
     * @param controller the game state controller to use
     */
    public void setController(GameStateController controller) {
        this.controller = controller;
        refresh();
    }

    /**
     * Sets the Go board panel for this control panel.
     *
     * @param boardPanel the Go board panel to use
     */
    public void setBoardPanel(GoBoardPanel boardPanel) {
        this.boardPanel = boardPanel;
    }

    /**
     * Refresh all display information from the controller.
     * Updates game metadata, move information, and button states.
     */
    public void refresh() {
        updateGameInfo();
        updateMoveInfo();
        updateButtonStates();
        
        // Also refresh the board panel if it exists
        if (boardPanel != null) {
            boardPanel.refresh();
        }
    }

    /**
     * Initialize all UI components and set up the layout.
     * Creates labels, buttons, and arranges them according to the specified layout.
     */
    private void setupUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Game information panel (North)
        JPanel gameInfoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        gameInfoPanel.setBorder(BorderFactory.createTitledBorder("Game Information"));
        
        blackPlayerLabel = new JLabel("Black: ");
        whitePlayerLabel = new JLabel("White: ");
        komiLabel = new JLabel("Komi: ");
        resultLabel = new JLabel("Result: ");
        
        gameInfoPanel.add(blackPlayerLabel);
        gameInfoPanel.add(whitePlayerLabel);
        gameInfoPanel.add(komiLabel);
        gameInfoPanel.add(resultLabel);

        // Navigation buttons panel (Center)
        JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        navigationPanel.setBorder(BorderFactory.createTitledBorder("Navigation"));
        
        firstButton = new JButton("⏮");
        previousButton = new JButton("⏪");
        nextButton = new JButton("⏩");
        lastButton = new JButton("⏭");
        
        // Set button tooltips
        firstButton.setToolTipText("Go to first move");
        previousButton.setToolTipText("Go to previous move");
        nextButton.setToolTipText("Go to next move");
        lastButton.setToolTipText("Go to last move");
        
        navigationPanel.add(firstButton);
        navigationPanel.add(previousButton);
        navigationPanel.add(nextButton);
        navigationPanel.add(lastButton);

        // Current move information panel (South)
        JPanel moveInfoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        moveInfoPanel.setBorder(BorderFactory.createTitledBorder("Move Information"));
        
        currentMoveLabel = new JLabel("Move: 0/0");
        moveInfoPanel.add(currentMoveLabel);

        // Add panels to main layout
        add(gameInfoPanel, BorderLayout.NORTH);
        add(navigationPanel, BorderLayout.CENTER);
        add(moveInfoPanel, BorderLayout.SOUTH);
    }

    /**
     * Set up action listeners for navigation buttons.
     * Connects button clicks to corresponding controller methods.
     */
    private void setupListeners() {
        firstButton.addActionListener(e -> {
            if (controller != null) {
                controller.goToStart();
                refresh();
            }
        });

        previousButton.addActionListener(e -> {
            if (controller != null) {
                controller.previousMove();
                refresh();
            }
        });

        nextButton.addActionListener(e -> {
            if (controller != null) {
                controller.nextMove();
                refresh();
            }
        });

        lastButton.addActionListener(e -> {
            if (controller != null) {
                controller.goToEnd();
                refresh();
            }
        });
    }

    /**
     * Update game metadata display from the controller.
     * Updates player names, komi, and result information.
     */
    private void updateGameInfo() {
        if (controller == null || controller.getGame() == null) {
            blackPlayerLabel.setText("Black: ");
            whitePlayerLabel.setText("White: ");
            komiLabel.setText("Komi: ");
            resultLabel.setText("Result: ");
            return;
        }

        com.goplayer.sgfviewer.model.Game game = controller.getGame();
        
        String blackPlayer = game.getPlayerBlack();
        blackPlayerLabel.setText("Black: " + (blackPlayer != null && !blackPlayer.isEmpty() ? blackPlayer : "Unknown"));
        
        String whitePlayer = game.getPlayerWhite();
        whitePlayerLabel.setText("White: " + (whitePlayer != null && !whitePlayer.isEmpty() ? whitePlayer : "Unknown"));
        
        String komi = game.getKomi();
        komiLabel.setText("Komi: " + (komi != null && !komi.isEmpty() ? komi : "0"));
        
        String result = game.getResult();
        resultLabel.setText("Result: " + (result != null && !result.isEmpty() ? result : "In progress"));
    }

    /**
     * Update current move information display.
     * Shows the current move number and total moves.
     */
    private void updateMoveInfo() {
        if (controller == null) {
            currentMoveLabel.setText("Move: 0/0");
            return;
        }

        int current = controller.getCurrentMoveIndex();
        int total = controller.getTotalMoves();
        
        currentMoveLabel.setText("Move: " + current + "/" + total);
    }

    /**
     * Update button states based on current game state.
     * Enables/disables navigation buttons appropriately.
     */
    private void updateButtonStates() {
        if (controller == null || controller.getGame() == null) {
            firstButton.setEnabled(false);
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            lastButton.setEnabled(false);
            return;
        }

        int current = controller.getCurrentMoveIndex();
        int total = controller.getTotalMoves();
        
        firstButton.setEnabled(current > 0);
        previousButton.setEnabled(current > 0);
        nextButton.setEnabled(current < total);
        lastButton.setEnabled(current < total);
    }
}