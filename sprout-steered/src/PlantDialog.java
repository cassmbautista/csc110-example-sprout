// The Add Plant / Edit Plant form. It collects what the user typed and hands it to Garden.
// If Garden says no, the message pops up and the form stays open so the user can fix it.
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
public class PlantDialog extends JDialog {
    private Garden garden;
    private Plant plantToEdit; // null when adding a new plant
    private boolean saved;

    private JTextField nameField;
    private JComboBox<Room> roomBox;
    private JTextField intervalField;
    private JTextField lastWateredField;

    public PlantDialog(JFrame owner, Garden garden, Plant plantToEdit) {
        // BEYOND CSC110: super(...) runs JDialog's constructor. "true" makes the dialog modal.
        super(owner, true);
        this.garden = garden;
        this.plantToEdit = plantToEdit;
        saved = false;
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(buildFields(), BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(content);
        if (plantToEdit == null) {
            setTitle("Add Plant");
        } else {
            setTitle("Edit Plant");
            fillInPlant();
        }
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    // True if OK was clicked and Garden accepted the plant.
    public boolean wasSaved() {
        return saved;
    }

    private JPanel buildFields() {
        nameField = new JTextField(15);
        roomBox = new JComboBox<Room>();
        for (Room room : garden.getRooms()) {
            roomBox.addItem(room); // Room.toString() shows the name
        }
        intervalField = new JTextField(5);
        lastWateredField = new JTextField(5);
        JPanel fields = new JPanel(new GridLayout(0, 2, 6, 6));
        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Room:"));
        fields.add(roomBox);
        fields.add(new JLabel("Water every (days):"));
        fields.add(intervalField);
        if (plantToEdit == null) {
            fields.add(new JLabel("Last watered on day (optional, today is " + garden.getToday() + "):"));
            fields.add(lastWateredField);
        }
        return fields;
    }

    private JPanel buildButtons() {
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        // BEYOND CSC110: "e -> okClicked()" is a lambda: a tiny method Swing runs when the button is clicked.
        // OK button -> okClicked() -> garden.addPlant(...) when adding, or garden.editPlant(...) when editing
        okButton.addActionListener(e -> okClicked());
        // Cancel button -> no Garden call, just closes the form
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(okButton); // pressing Enter clicks OK
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);
        return buttons;
    }

    // Edit mode: start the form with the plant's current values.
    private void fillInPlant() {
        nameField.setText(plantToEdit.getName());
        roomBox.setSelectedItem(plantToEdit.getRoom());
        intervalField.setText("" + plantToEdit.getWaterInterval());
    }

    private void okClicked() {
        Room room = roomBox.getItemAt(roomBox.getSelectedIndex()); // null if there are no rooms
        String message;
        if (plantToEdit == null) {
            message = garden.addPlant(nameField.getText(), room, intervalField.getText(), lastWateredField.getText());
        } else {
            message = garden.editPlant(plantToEdit, nameField.getText(), room, intervalField.getText());
        }
        if (message.equals("")) {
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, message, "Sprout", JOptionPane.WARNING_MESSAGE);
        }
    }
}
