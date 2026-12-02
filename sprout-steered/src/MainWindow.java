// The main Sprout window: day bar on top, Rooms list on the left, plant table in the middle.
// It only shows things and passes clicks to Garden. Garden checks every rule (D15, D17, D26).
// History, filters, summaries, and Save come later; grey labels show where they will go.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// BEYOND CSC110: "extends JFrame" means MainWindow IS a window and gets all of JFrame's methods (inheritance).
public class MainWindow extends JFrame {
    private static final String[] COLUMNS = {"Name", "Room", "Every N days", "Last watered", "Status", "Days overdue"};

    private Garden garden;
    private ArrayList<Room> shownRooms;   // line i of the Rooms list is shownRooms.get(i)
    private ArrayList<Plant> shownPlants; // row i of the table is shownPlants.get(i) (D16)

    private JLabel dayLabel;
    private DefaultListModel<String> roomListModel;
    private JList<String> roomList;
    private DefaultTableModel plantTableModel;
    private JTable plantTable;

    public MainWindow(Garden garden) {
        this.garden = garden;
        shownRooms = new ArrayList<Room>();
        shownPlants = new ArrayList<Plant>();
        setTitle("Sprout");
        setLayout(new BorderLayout(8, 8));
        add(buildDayBar(), BorderLayout.NORTH);
        add(buildRoomsPanel(), BorderLayout.WEST);
        add(buildPlantsPanel(), BorderLayout.CENTER);
        add(buildHistoryPanel(), BorderLayout.EAST);
        add(placeholder("Summary: status counts, events by type, most overdue plant (coming later)"), BorderLayout.SOUTH);
        refresh();
        setSize(1100, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ---------- Building the window ----------
    // BEYOND CSC110: "e -> nextDayClicked()" is a lambda: a tiny method Swing runs when the button is clicked.

    private JPanel buildDayBar() {
        dayLabel = new JLabel();
        JButton nextDayButton = new JButton("Next Day");
        // Next Day button -> nextDayClicked() -> garden.nextDay()
        nextDayButton.addActionListener(e -> nextDayClicked());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.add(dayLabel);
        bar.add(nextDayButton);
        bar.add(placeholder("Save button (coming later)"));
        return bar;
    }

    private JPanel buildRoomsPanel() {
        roomListModel = new DefaultListModel<String>();
        roomList = new JList<String>(roomListModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton addButton = new JButton("Add");
        JButton renameButton = new JButton("Rename");
        JButton deleteButton = new JButton("Delete");
        // Add room button -> addRoomClicked() -> garden.addRoom(name)
        addButton.addActionListener(e -> addRoomClicked());
        // Rename room button -> renameRoomClicked() -> garden.renameRoom(room, newName)
        renameButton.addActionListener(e -> renameRoomClicked());
        // Delete room button -> deleteRoomClicked() -> garden.deleteRoom(room)
        deleteButton.addActionListener(e -> deleteRoomClicked());
        JPanel buttons = new JPanel(new GridLayout(3, 1, 4, 4)); // stacked, so the panel can stay narrow
        buttons.add(addButton);
        buttons.add(renameButton);
        buttons.add(deleteButton);
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Rooms"));
        panel.add(new JScrollPane(roomList), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(210, 0));
        return panel;
    }

    private JPanel buildPlantsPanel() {
        plantTableModel = new DefaultTableModel(COLUMNS, 0);
        plantTable = new JTable(plantTableModel);
        plantTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // BEYOND CSC110: removing the cell editor makes the table read-only. Changes go through Edit Plant.
        plantTable.setDefaultEditor(Object.class, null);
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Plants"));
        panel.add(placeholder("Search box, Room filter, Status filter (coming in UI 2)"), BorderLayout.NORTH);
        panel.add(new JScrollPane(plantTable), BorderLayout.CENTER);
        panel.add(buildPlantButtons(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPlantButtons() {
        JButton addButton = new JButton("Add Plant");
        JButton editButton = new JButton("Edit Plant");
        JButton deleteButton = new JButton("Delete Plant");
        // Add Plant button -> addPlantClicked() -> PlantDialog -> garden.addPlant(name, room, intervalText, lastWateredText)
        addButton.addActionListener(e -> addPlantClicked());
        // Edit Plant button -> editPlantClicked() -> PlantDialog -> garden.editPlant(plant, newName, newRoom, intervalText)
        editButton.addActionListener(e -> editPlantClicked());
        // Delete Plant button -> deletePlantClicked() -> confirm (D25) -> garden.deletePlant(plant)
        deleteButton.addActionListener(e -> deletePlantClicked());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        return buttons;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("History"));
        panel.add(placeholder("Coming in UI 2"), BorderLayout.NORTH);
        panel.setPreferredSize(new Dimension(220, 0));
        return panel;
    }

    // A grey label that marks where a later feature will go.
    private JLabel placeholder(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.GRAY);
        return label;
    }

    // ---------- Showing the garden ----------

    // Redraws everything from Garden. Called after every change.
    private void refresh() {
        dayLabel.setText("Today is Day " + garden.getToday());
        refreshRooms();
        refreshPlants();
    }

    // Rebuilds the Rooms list as "Kitchen (2)" and keeps the same room selected.
    private void refreshRooms() {
        Room selected = selectedRoom();
        shownRooms = garden.getRooms();
        roomListModel.clear();
        for (Room room : shownRooms) {
            roomListModel.addElement(room.getName() + " (" + garden.countPlantsInRoom(room) + ")");
        }
        selectRoom(selected);
    }

    // Rebuilds the table, one row per plant, and keeps the same plant selected.
    private void refreshPlants() {
        Plant selected = selectedPlant();
        shownPlants = garden.getPlants();
        plantTableModel.setRowCount(0);
        int today = garden.getToday();
        for (Plant plant : shownPlants) {
            String[] row = {plant.getName(), plant.getRoom().getName(), "" + plant.getWaterInterval(),
                    lastWateredText(plant), plant.getStatus(today), daysOverdueText(plant, today)};
            plantTableModel.addRow(row);
        }
        selectPlant(selected);
    }

    // Display only: Plant uses day 0 to mean "never watered", so the table shows "Never".
    private String lastWateredText(Plant plant) {
        int day = plant.getLastWatered();
        if (day == 0) {
            return "Never";
        }
        return "Day " + day;
    }

    // Display only: blank instead of 0, so the overdue plants stand out (like the prototype).
    private String daysOverdueText(Plant plant, int today) {
        int days = plant.getDaysOverdue(today);
        if (days == 0) {
            return "";
        }
        return "" + days;
    }

    // Display only: "1 care event" but "2 care events".
    private String countText(int count, String word) {
        if (count == 1) {
            return count + " " + word;
        }
        return count + " " + word + "s";
    }

    // ---------- Selection: turning a row number into an object, and back (D16) ----------

    // The selected Room object, or null if nothing is selected.
    private Room selectedRoom() {
        int index = roomList.getSelectedIndex();
        if (index == -1) {
            return null;
        }
        return shownRooms.get(index);
    }

    private void selectRoom(Room room) {
        for (int i = 0; i < shownRooms.size(); i++) {
            if (shownRooms.get(i) == room) {
                roomList.setSelectedIndex(i);
            }
        }
    }

    // The selected Plant object, or null if no row is selected.
    private Plant selectedPlant() {
        int row = plantTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return shownPlants.get(row);
    }

    private void selectPlant(Plant plant) {
        for (int i = 0; i < shownPlants.size(); i++) {
            if (shownPlants.get(i) == plant) {
                plantTable.setRowSelectionInterval(i, i);
            }
        }
    }

    // ---------- Messages ----------

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Sprout", JOptionPane.WARNING_MESSAGE);
    }

    // Garden returns "" when a change worked, or a message saying what's wrong (D15).
    // Shows the message in a pop-up. Returns true if the change worked.
    private boolean worked(String message) {
        if (message.equals("")) {
            return true;
        }
        showError(message);
        return false;
    }

    // ---------- What each button does ----------

    private void nextDayClicked() {
        garden.nextDay();
        refresh();
    }

    private void addRoomClicked() {
        String name = JOptionPane.showInputDialog(this, "Room name:");
        if (name == null) {
            return; // Cancel was clicked
        }
        if (worked(garden.addRoom(name))) {
            refresh();
        }
    }

    private void renameRoomClicked() {
        Room room = selectedRoom();
        if (room == null) {
            showError("Pick a room first.");
            return;
        }
        String newName = JOptionPane.showInputDialog(this, "New name for " + room.getName() + ":", room.getName());
        if (newName == null) {
            return; // Cancel was clicked
        }
        if (worked(garden.renameRoom(room, newName))) {
            refresh();
        }
    }

    private void deleteRoomClicked() {
        Room room = selectedRoom();
        if (room == null) {
            showError("Pick a room first.");
            return;
        }
        if (worked(garden.deleteRoom(room))) {
            refresh();
        }
    }

    private void addPlantClicked() {
        PlantDialog dialog = new PlantDialog(this, garden, null);
        dialog.setVisible(true); // waits here until the form closes
        if (dialog.wasSaved()) {
            refresh();
            ArrayList<Plant> plants = garden.getPlants();
            selectPlant(plants.get(plants.size() - 1)); // Garden adds new plants to the end of its list
        }
    }

    private void editPlantClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick a plant first.");
            return;
        }
        PlantDialog dialog = new PlantDialog(this, garden, plant);
        dialog.setVisible(true); // waits here until the form closes
        if (dialog.wasSaved()) {
            refresh(); // same Plant object, so refresh keeps it selected
        }
    }

    // Asks first, because the plant's whole history goes with it (D25).
    private void deletePlantClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick a plant first.");
            return;
        }
        int eventCount = plant.getCareEvents().size();
        String question = "Delete " + plant.getName() + " and its " + countText(eventCount, "care event") + "?";
        int answer = JOptionPane.showConfirmDialog(this, question, "Delete plant", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            garden.deletePlant(plant);
            refresh();
        }
    }
}
