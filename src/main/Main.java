package main;

import ui.MainFrame;
import ui.UITheme;

import javax.swing.*;

/**
 * Application entry point for the AI Farming Assistant.
 *
 * Responsibilities:
 *  1. Apply global Look and Feel settings
 *  2. Launch the main Swing window on the Event Dispatch Thread (EDT)
 *
 * Run Instructions:
 *  1. Ensure sqlite-jdbc-*.jar is in the /lib directory
 *  2. Compile all sources: javac -cp "lib/*;src" src/**\/*.java -d out/
 *  3. Run: java -cp "out;lib/*" main.Main
 *  (Or use run.bat on Windows)
 *
 * @author FarmingAssistant
 * @version 1.0
 */
public class Main {

    /**
     * Main method — application entry point.
     *
     * @param args  Command-line arguments (not used)
     */
    public static void main(String[] args) {

        // Apply theme settings before any Swing component is created
        UITheme.applyLookAndFeel();

        // Launch the application on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                new MainFrame();
                System.out.println("[App] AI Farming Assistant started successfully.");
            } catch (Exception e) {
                System.err.println("[App ERROR] Failed to start application: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                    null,
                    "Failed to start the application:\n" + e.getMessage() +
                    "\n\nEnsure sqlite-jdbc.jar is in the /lib folder.",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
