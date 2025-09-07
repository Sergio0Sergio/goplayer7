package com.goplayer.sgfviewer;

import com.goplayer.sgfviewer.ui.SgfViewerFrame;

import javax.swing.*;
import java.io.File;

/**
 * Main entry point for the SGF Go Game Viewer application.
 * Launches the GUI-based SGF viewer with proper Swing threading and error handling.
 *
 * Usage: java -jar sgfviewer.jar [sgf-file-path]
 *
 * @author GoPlayer Team
 * @version 1.0
 */
public class Main {
    
    private static final String APP_NAME = "SGF Go Game Viewer";
    private static final String VERSION = "1.0";
    
    /**
     * Main application entry point.
     *
     * @param args command line arguments - optional SGF file path to load on startup
     */
    public static void main(String[] args) {
        try {
            startup(args);
        } catch (Throwable t) {
            // Last resort error handling
            System.err.println("Fatal error during application startup:");
            t.printStackTrace();
            
            // Attempt to show error dialog if possible
            try {
                JOptionPane.showMessageDialog(
                    null,
                    "Fatal error during startup: " + t.getMessage() + "\n" +
                    "Please check the console for details.",
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                // Could not show dialog, console output is all we have
            }
            
            System.exit(1);
        }
    }
    
    /**
     * Performs the actual application startup.
     *
     * @param args command line arguments
     */
    private static void startup(String[] args) {
        System.out.println(APP_NAME + " v" + VERSION + " - Starting application...");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name") + " " +
                          System.getProperty("os.version"));
        
        // Configure Swing properties for better appearance
        configureSwing();
        
        // Launch GUI in the Swing event dispatch thread
        SwingUtilities.invokeLater(() -> createAndShowGUI(args));
    }
    
    /**
     * Configures Swing properties for optimal appearance and behavior.
     */
    private static void configureSwing() {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("System look and feel set successfully");
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
            System.err.println("Using default Swing look and feel");
        }
        
        // Enable anti-aliasing for better text rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Additional Swing configuration for better UX
        UIManager.put("swing.boldMetal", Boolean.FALSE);
    }
    
    /**
     * Creates and shows the main application GUI.
     *
     * @param args command line arguments
     */
    private static void createAndShowGUI(String[] args) {
        try {
            System.out.println("Creating main application window...");
            
            // Create main application window
            SgfViewerFrame frame = new SgfViewerFrame();
            
            // Handle command line arguments
            if (args.length > 0) {
                handleCommandLineArgs(frame, args);
            } else {
                System.out.println("No SGF file provided, starting with empty board");
            }
            
            // Make window visible
            frame.setVisible(true);
            System.out.println("Application started successfully");
            
        } catch (Exception e) {
            System.err.println("Error creating GUI: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(
                null,
                "Error creating application interface: " + e.getMessage(),
                "Startup Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Handles command line arguments for loading an SGF file.
     *
     * @param frame the main application frame
     * @param args command line arguments
     */
    private static void handleCommandLineArgs(SgfViewerFrame frame, String[] args) {
        String filePath = args[0];
        System.out.println("Attempting to load SGF file: " + filePath);
        
        File sgfFile = new File(filePath);
        
        if (!sgfFile.exists()) {
            showErrorDialog(frame, "File not found: " + sgfFile.getAbsolutePath());
            return;
        }
        
        if (!sgfFile.isFile()) {
            showErrorDialog(frame, "Path is not a file: " + sgfFile.getAbsolutePath());
            return;
        }
        
        if (!sgfFile.canRead()) {
            showErrorDialog(frame, "Cannot read file: " + sgfFile.getAbsolutePath());
            return;
        }
        
        try {
            frame.loadGame(sgfFile);
            System.out.println("Successfully loaded SGF file: " + filePath);
        } catch (Exception e) {
            System.err.println("Error loading SGF file: " + e.getMessage());
            e.printStackTrace();
            
            showErrorDialog(frame,
                "Error loading SGF file: " + e.getMessage() + "\n" +
                "Please check that the file is a valid SGF format.");
        }
    }
    
    /**
     * Shows an error dialog with the specified message.
     *
     * @param parent the parent component (may be null)
     * @param message the error message
     */
    private static void showErrorDialog(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(
            parent,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}