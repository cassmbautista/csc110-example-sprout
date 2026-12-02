// Sprout's look: the colors, fonts, and button styles every window uses, kept in one place.
// Nothing here knows about plants or rules. It only changes how Swing draws things.
// BEYOND CSC110: this whole class is Swing styling (look and feel, colors, fonts, borders).
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;

public class SproutTheme {
    public static final Color GREEN = new Color(0x2C6B42);
    public static final Color INK = new Color(0x1E3328);
    public static final Color BACKGROUND = new Color(0xF5F2E8);
    public static final Color CARD = new Color(0xFBFAF4);
    public static final Color LINE = new Color(0xCBD8C6);
    public static final Color MUTED = new Color(0x5A6B60);
    public static final Color WHITE = new Color(0xFFFFFF);

    // Status colors: a light background for the row, a dark color for the word (color is never the only signal).
    public static final Color OVERDUE_BACKGROUND = new Color(0xF8D9D2);
    public static final Color OVERDUE_TEXT = new Color(0x9B2C1A);
    public static final Color DUE_BACKGROUND = new Color(0xFBEBC2);
    public static final Color DUE_TEXT = new Color(0x7A5300);
    public static final Color OK_BACKGROUND = new Color(0xE3F0E3);

    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 24);

    // Called once by Main before any window opens. Uses the "Nimbus" look so Sprout looks the same on Mac and Windows.
    public static void apply() {
        // BEYOND CSC110: setLookAndFeel can throw an exception; if Nimbus isn't available we keep the default look.
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (Exception e) {
            System.out.println("Using the default look: " + e.getMessage());
        }
        UIManager.put("nimbusBase", GREEN);
        UIManager.put("nimbusFocus", GREEN);
        UIManager.put("nimbusSelectionBackground", GREEN);
        UIManager.put("control", BACKGROUND);
        UIManager.put("defaultFont", BODY);
    }

    // The one button on a panel you'll click most (like Water Today): filled green with white text.
    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(GREEN);
        button.setForeground(WHITE);
        button.setFont(BOLD);
        return button;
    }

    // A rounded-looking card edge with a bold title, used around Rooms, Plants, and History.
    public static Border cardBorder(String title) {
        Border line = BorderFactory.createLineBorder(LINE, 1, true);
        Border titled = BorderFactory.createTitledBorder(line, title, 0, 0, HEADING, INK);
        return BorderFactory.createCompoundBorder(titled, BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }

    // A small colored "chip" for the summary bar, like "2 Overdue".
    public static JLabel chip(Color background, Color text) {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setBackground(background);
        label.setForeground(text);
        label.setFont(BOLD);
        label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return label;
    }
}
