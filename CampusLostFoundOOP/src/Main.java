package campuslostfound;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Campus Lost and Found Intelligent System.
 * Launches the Java Swing graphical user interface safely on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Use the cross-platform Look and Feel so custom button colors
                    // and borders appear consistently on Windows, macOS, and Linux.
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ex) {
                    // Fall back to default Swing Look and Feel if needed.
                }

                CampusLostFoundGUI gui = new CampusLostFoundGUI();
                gui.setVisible(true);
            }
        });
    }
}
