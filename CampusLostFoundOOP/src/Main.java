package campuslostfound;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Campus Lost and Found Intelligent System.
 * Configures look-and-feel, installs a global uncaught exception handler,
 * and launches the Login & Registration interface safely on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        installGlobalExceptionHandler();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Use the cross-platform Look and Feel so custom button colors,
                    // rounded borders, and table badges render consistently on all OSes.
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ex) {
                    System.err.println("Look and Feel fallback active: " + ex.getMessage());
                }

                ThemePalette.applyGlobalUiDefaults();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }

    private static void installGlobalExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, final Throwable throwable) {
                throwable.printStackTrace(System.err);
                final String detail = (throwable.getMessage() == null || throwable.getMessage().trim().isEmpty())
                        ? throwable.getClass().getSimpleName()
                        : throwable.getMessage();
                if (!java.awt.GraphicsEnvironment.isHeadless()) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            JOptionPane.showMessageDialog(
                                    null,
                                    "An unexpected error occurred (" + detail + ").\n"
                                    + "Your saved data remains protected.",
                                    "Application Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    });
                }
            }
        });
    }
}
