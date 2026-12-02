// Starts Sprout: loads the garden from data/sprout.txt with SproutFile, then opens the main window.
// SproutFile never crashes on a missing or bad file; it starts empty and the window shows its message (D8, D20).
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SproutTheme.apply(); // colors and fonts for every window (see SproutTheme)
        SproutFile file = new SproutFile("data/sprout.txt");
        Garden garden = file.load();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> openWindow(garden, file));
    }

    private static void openWindow(Garden garden, SproutFile file) {
        MainWindow window = new MainWindow(garden, file);
        window.setVisible(true);
        window.showLoadMessage();
    }
}
