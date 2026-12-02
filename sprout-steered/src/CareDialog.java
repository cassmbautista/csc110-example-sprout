// The Log Care form for one plant: type, day (starts at today), and an optional note.
// It hands what was typed to Garden.logCare. If Garden says no, the message pops up and the form stays open.
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// BEYOND CSC110: "extends JDialog" makes this a pop-up window (inheritance). "Modal" means the main window waits for it.
public class CareDialog extends JDialog {
    private Garden garden;
    private Plant plant;
    private boolean saved;

    private JComboBox<String> typeBox;
    private JTextField dayField;
    private JTextField noteField;

    public CareDialog(JFrame owner, Garden garden, Plant plant) {
        // BEYOND CSC110: super(...) runs JDialog's constructor. "true" makes the dialog modal.
        super(owner, true);
        this.garden = garden;
        this.plant = plant;
        saved = false;
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(buildFields(), BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(content);
        setTitle("Log Care: " + plant.getName());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    // True if OK was clicked and Garden accepted the care event.
    public boolean wasSaved() {
        return saved;
    }

    private JPanel buildFields() {
        typeBox = new JComboBox<String>();
        typeBox.addItem(CareEvent.WATER);
        typeBox.addItem(CareEvent.FERTILIZE);
        typeBox.addItem(CareEvent.REPOT);
        dayField = new JTextField("" + garden.getToday(), 5); // most care happens today
        noteField = new JTextField(15);
        JPanel fields = new JPanel(new GridLayout(0, 2, 6, 6));
        fields.add(new JLabel("Type:"));
        fields.add(typeBox);
        fields.add(new JLabel("Day (today is " + garden.getToday() + "):"));
        fields.add(dayField);
        fields.add(new JLabel("Note (optional):"));
        fields.add(noteField);
        return fields;
    }

    private JPanel buildButtons() {
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        // BEYOND CSC110: "e -> okClicked()" is a lambda: a tiny method Swing runs when the button is clicked.
        // OK button -> okClicked() -> garden.logCare(plant, type, dayText, note)
        okButton.addActionListener(e -> okClicked());
        // Cancel button -> no Garden call, just closes the form
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(okButton); // pressing Enter clicks OK
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);
        return buttons;
    }

    private void okClicked() {
        String type = typeBox.getItemAt(typeBox.getSelectedIndex());
        String message = garden.logCare(plant, type, dayField.getText(), noteField.getText());
        if (message.equals("")) {
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, message, "Sprout", JOptionPane.WARNING_MESSAGE);
        }
    }
}
