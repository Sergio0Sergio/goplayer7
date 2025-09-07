package com.goplayer.sgfviewer.ui;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.parser.SgfParser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;

/**
 * Main application window for the SGF Go Game Viewer.
 * Provides a complete GUI for viewing and navigating Go games stored in SGF format.
 */
public class SgfViewerFrame extends JFrame {
    
    private GameStateController controller;
    private GoBoardPanel boardPanel;
    private ControlPanel controlPanel;
    private JMenuBar menuBar;
    private JMenu fileMenu;
    private JMenuItem openMenuItem;
    private JMenuItem exitMenuItem;

    /**
     * Creates a new SgfViewerFrame with default settings.
     * Initializes the frame and all its components.
     */
    public SgfViewerFrame() {
        initialize();
    }

    /**
     * Initializes the frame and all its components.
     * Sets up the window properties, menu bar, layout, and event listeners.
     */
    private void initialize() {
        // Set window properties
        setTitle("SGF Go Game Viewer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Initialize controller
        controller = new GameStateController(null);
        
        // Setup components
        setupMenu();
        setupLayout();
        setupListeners();
        
        // Refresh display
        refresh();
    }

    /**
     * Creates and configures the menu bar.
     * Sets up the File menu with Open and Exit options.
     */
    private void setupMenu() {
        menuBar = new JMenuBar();
        
        // Create File menu
        fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        
        // Create Open menu item
        openMenuItem = new JMenuItem("Open");
        openMenuItem.setMnemonic('O');
        openMenuItem.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));
        openMenuItem.addActionListener((ActionEvent e) -> openSgfFile());
        
        // Create Exit menu item
        exitMenuItem = new JMenuItem("Exit");
        exitMenuItem.setMnemonic('X');
        exitMenuItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        exitMenuItem.addActionListener((ActionEvent e) -> System.exit(0));
        
        // Add items to File menu
        fileMenu.add(openMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitMenuItem);
        
        // Add File menu to menu bar
        menuBar.add(fileMenu);
        
        // Set the menu bar
        setJMenuBar(menuBar);
    }

    /**
     * Sets up the main layout using JSplitPane.
     * Creates a split pane with the board on the left and controls on the right.
     */
    private void setupLayout() {
        // Create UI components
        boardPanel = new GoBoardPanel(controller);
        controlPanel = new ControlPanel(controller, boardPanel);
        
        // Create split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, boardPanel, controlPanel);
        splitPane.setDividerLocation(0.7); // 70% for board, 30% for controls
        splitPane.setResizeWeight(0.7);
        splitPane.setOneTouchExpandable(true);
        splitPane.setContinuousLayout(true);
        
        // Add split pane to frame
        setContentPane(splitPane);
    }

    /**
     * Sets up event listeners for the frame.
     * Handles window resizing and component refresh.
     */
    private void setupListeners() {
        // Handle window resize
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                refresh();
            }
        });
    }

    /**
     * Opens a file chooser dialog to select and load an SGF file.
     */
    private void openSgfFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "SGF Files", "sgf"));
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                loadGame(selectedFile);
            } catch (IOException e) {
                showError("Error loading file: " + e.getMessage());
            }
        }
    }

    /**
     * Loads a game from the specified SGF file.
     * 
     * @param file the SGF file to load
     * @throws IOException if there's an error reading the file
     */
    public void loadGame(File file) throws IOException {
        Game game = SgfParser.parse(file);
        controller.loadGame(game);
        refresh();
    }

    /**
     * Sets the game state controller for this frame.
     *
     * @param controller the game state controller to use
     */
    public void setController(GameStateController controller) {
        this.controller = controller;
        if (boardPanel != null) {
            boardPanel.setController(controller);
        }
        if (controlPanel != null) {
            controlPanel.setController(controller);
            controlPanel.setBoardPanel(boardPanel);
        }
        refresh();
    }

    /**
     * Refreshes all components from the controller.
     * Updates the board display and control panel information.
     */
    public void refresh() {
        if (boardPanel != null) {
            boardPanel.refresh();
        }
        if (controlPanel != null) {
            controlPanel.refresh();
        }
    }

    /**
     * Displays an error dialog with the specified message.
     * 
     * @param message the error message to display
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Main method to launch the SGF viewer application.
     * 
     * @param args command line arguments - first argument can be an SGF file to load
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Use default look and feel if system look and feel is not available
            }
            
            SgfViewerFrame frame = new SgfViewerFrame();
            frame.setVisible(true);
            
            // If a file is provided as argument, load it
            if (args.length > 0) {
                try {
                    frame.loadGame(new File(args[0]));
                } catch (IOException e) {
                    frame.showError("Error loading file: " + e.getMessage());
                }
            }
        });
    }
}