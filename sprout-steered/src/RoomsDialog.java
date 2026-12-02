// The Rooms window: add, rename, and delete rooms. Opened from the Rooms... button on the main window.
// It only shows the rooms and passes clicks to Garden. Garden checks every rule (D15, D17).
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

// BEYOND CSC110: "extends JDialog" makes this a pop-up window (inheritance). "Modal" means the main window waits for it.
public class RoomsDialog extends JDialog {
    private Garden garden;
    private ArrayList<Room> shownRooms; // line i of the list is shownRooms.get(i) (D16)
    private DefaultListModel<String> listModel;
    private JList<String> roomList;
    private JButton renameButton;
    private JButton deleteButton;

    public RoomsDialog(JFrame owner, Garden garden) {
        // BEYOND CSC110: super(...) runs JDialog's constructor. "true" makes the dialog modal.
        super(owner, "Rooms", true);
        this.garden = garden;
        shownRooms = new ArrayList<Room>();
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(SproutTheme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel hint = new JLabel("Every plant lives in a room. A room must be empty before you delete it.");
        hint.setForeground(SproutTheme.MUTED);
        content.add(hint, BorderLayout.NORTH);
        content.add(buildList(), BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.EAST);
        setContentPane(content);
        refresh();
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(520, 340);
        setLocationRelativeTo(owner);
    }

    private JScrollPane buildList() {
        listModel = new DefaultListModel<String>();
        roomList = new JList<String>(listModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomList.setFixedCellHeight(28);
        roomList.setFont(SproutTheme.BODY);
        // Picking a room only turns the Rename / Delete buttons on (no Garden change)
        roomList.addListSelectionListener(e -> updateButtons());
        JScrollPane scroll = new JScrollPane(roomList);
        scroll.setPreferredSize(new Dimension(260, 0));
        return scroll;
    }

    private JPanel buildButtons() {
        JButton addButton = SproutTheme.primaryButton("Add Room");
        renameButton = new JButton("Rename");
        deleteButton = new JButton("Delete");
        JButton doneButton = new JButton("Done");
        // Add room button -> addClicked() -> garden.addRoom(name)
        addButton.addActionListener(e -> addClicked());
        // Rename room button -> renameClicked() -> garden.renameRoom(room, newName)
        renameButton.addActionListener(e -> renameClicked());
        // Delete room button -> deleteClicked() -> garden.deleteRoom(room)
        deleteButton.addActionListener(e -> deleteClicked());
        // Done button -> closes this window; the main window redraws itself after
        doneButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new GridLayout(5, 1, 6, 6));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(renameButton);
        buttons.add(deleteButton);
        buttons.add(new JLabel());
        buttons.add(doneButton);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(buttons, BorderLayout.NORTH);
        return holder;
    }

    // Rebuilds the list as "Kitchen (2 plants)" and keeps the same Room object selected.
    private void refresh() {
        Room selected = selectedRoom();
        shownRooms = garden.getRooms();
        listModel.clear();
        for (Room room : shownRooms) {
            int count = garden.countPlantsInRoom(room);
            String plants = " plants)";
            if (count == 1) {
                plants = " plant)";
            }
            listModel.addElement(room.getName() + "  (" + count + plants);
        }
        for (int i = 0; i < shownRooms.size(); i++) {
            if (shownRooms.get(i) == selected) {
                roomList.setSelectedIndex(i);
            }
        }
        updateButtons();
    }

    private void updateButtons() {
        boolean picked = selectedRoom() != null;
        renameButton.setEnabled(picked);
        deleteButton.setEnabled(picked);
    }

    // The selected Room object, or null if nothing is selected.
    private Room selectedRoom() {
        int index = roomList.getSelectedIndex();
        if (index == -1) {
            return null;
        }
        return shownRooms.get(index);
    }

    // Garden returns "" when a change worked, or a message saying what's wrong (D15).
    private boolean worked(String message) {
        if (message.equals("")) {
            return true;
        }
        JOptionPane.showMessageDialog(this, message, "Sprout", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private void addClicked() {
        String name = JOptionPane.showInputDialog(this, "Room name:");
        if (name != null && worked(garden.addRoom(name))) {
            refresh();
        }
    }

    private void renameClicked() {
        Room room = selectedRoom();
        String newName = JOptionPane.showInputDialog(this, "New name for " + room.getName() + ":", room.getName());
        if (newName != null && worked(garden.renameRoom(room, newName))) {
            refresh();
        }
    }

    private void deleteClicked() {
        if (worked(garden.deleteRoom(selectedRoom()))) {
            refresh();
        }
    }
}
