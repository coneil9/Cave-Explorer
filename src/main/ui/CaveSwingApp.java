package ui;

import javax.swing.SwingUtilities;

// Launches the Swing GUI for Cave Lantern.
public final class CaveSwingApp {

    // EFFECTS: starts the Swing GUI on the event dispatch thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CaveFrame().setVisible(true));
    }
}
