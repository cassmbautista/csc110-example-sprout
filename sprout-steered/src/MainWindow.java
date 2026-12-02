// The main Sprout window: day bar on top, Rooms list on the left, filters + plant table in the middle,
// the selected plant's History on the right, and the Summary along the bottom.
// It only shows things and passes clicks to Garden. Garden checks every rule (D15, D17, D26).
// Saving goes through SproutFile: the Save button, and again when the window closes (D8, D20).
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// BEYOND CSC110: "extends JFrame" means MainWindow IS a window and gets all of JFrame's methods (inheritance).
public class MainWindow extends JFrame {
    private static final String[] COLUMNS = {"Name", "Room", "Water every", "Last watered", "Status", "Overdue by"};
    private static final String[] HISTORY_COLUMNS = {"Day", "Type", "Note"};
    private static final String ANY_STATUS = "Any status";

    private Garden garden;
    private SproutFile file;
    private boolean loadWasDamaged;           // true = don't save on close, so a damaged file isn't overwritten (D20)
    private ArrayList<Room> shownRooms;      // line i of the Rooms list is shownRooms.get(i)
    private ArrayList<Plant> shownPlants;     // row i of the table is shownPlants.get(i) (D16)
    private ArrayList<CareEvent> shownEvents; // row i of the History table is shownEvents.get(i) (D13)
    private ArrayList<Room> filterRooms;      // Room filter item i is filterRooms.get(i - 1); item 0 is "Any room"
    private boolean rebuildingFilter;         // true while refresh() refills the Room filter (see filtersChanged)

    private JLabel dayLabel;
    private DefaultListModel<String> roomListModel;
    private JList<String> roomList;
    private JTextField searchField;
    private JComboBox<String> roomFilterBox;
    private JComboBox<String> statusFilterBox;
    private DefaultTableModel plantTableModel;
    private JTable plantTable;
    private JPanel historyPanel;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;
    private JLabel overdueChip;
    private JLabel dueTodayChip;
    private JLabel okChip;
    private JLabel typeSummaryLabel;
    private JLabel mostOverdueLabel;

    // Buttons that only make sense when something is selected (see updateButtons).
    private JButton renameRoomButton;
    private JButton deleteRoomButton;
    private JButton waterButton;
    private JButton editPlantButton;
    private JButton deletePlantButton;
    private JButton logCareButton;
    private JButton deleteEventButton;

    public MainWindow(Garden garden, SproutFile file) {
        this.garden = garden;
        this.file = file;
        loadWasDamaged = file.isDamaged();
        shownRooms = new ArrayList<Room>();
        shownPlants = new ArrayList<Plant>();
        shownEvents = new ArrayList<CareEvent>();
        filterRooms = new ArrayList<Room>();
        rebuildingFilter = false;
        setTitle("Sprout: plant care tracker");
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(SproutTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        content.add(buildDayBar(), BorderLayout.NORTH);
        content.add(buildRoomsPanel(), BorderLayout.WEST);
        content.add(buildPlantsPanel(), BorderLayout.CENTER);
        content.add(buildHistoryPanel(), BorderLayout.EAST);
        content.add(buildSummaryPanel(), BorderLayout.SOUTH);
        setContentPane(content);
        refresh();
        setSize(1240, 680);
        setLocationRelativeTo(null);
        // BEYOND CSC110: instead of closing straight away, the X button runs windowClosing() below.
        // "new WindowAdapter() { ... }" is an anonymous class: a one-off object with just the method we need.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                closeClicked();
            }
        });
    }

    // Called by Main once the window is showing: pops up "No save file found", "N lines were skipped", etc.
    public void showLoadMessage() {
        if (!file.getLoadMessage().equals("")) {
            JOptionPane.showMessageDialog(this, file.getLoadMessage());
        }
    }

    // ---------- Building the window ----------
    // BEYOND CSC110: "e -> nextDayClicked()" is a lambda: a tiny method Swing runs when the button is clicked.

    // Top bar: the app name on the left, today's day with Next Day in the middle, Save on the right.
    private JPanel buildDayBar() {
        JLabel title = new JLabel("Sprout");
        title.setFont(SproutTheme.TITLE);
        title.setForeground(SproutTheme.GREEN);
        dayLabel = new JLabel();
        dayLabel.setFont(SproutTheme.HEADING);
        dayLabel.setForeground(SproutTheme.INK);
        JButton nextDayButton = SproutTheme.primaryButton("Next Day  >");
        nextDayButton.setToolTipText("Move to tomorrow. Statuses and the summary update.");
        // Next Day button -> nextDayClicked() -> garden.nextDay()
        nextDayButton.addActionListener(e -> nextDayClicked());
        JButton saveButton = new JButton("Save");
        saveButton.setToolTipText("Save now. Sprout also saves when you close the window.");
        // Save button -> saveClicked() -> file.save(garden)
        saveButton.addActionListener(e -> saveClicked());
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        middle.setOpaque(false);
        middle.add(dayLabel);
        middle.add(nextDayButton);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(title, BorderLayout.WEST);
        bar.add(middle, BorderLayout.CENTER);
        bar.add(saveButton, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildRoomsPanel() {
        roomListModel = new DefaultListModel<String>();
        roomList = new JList<String>(roomListModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomList.setFixedCellHeight(28);
        roomList.setFont(SproutTheme.BODY);
        // Picking a room only turns the Rename / Delete buttons on (no Garden change)
        roomList.addListSelectionListener(e -> updateButtons());
        JButton addButton = new JButton("Add Room");
        renameRoomButton = new JButton("Rename");
        deleteRoomButton = new JButton("Delete");
        deleteRoomButton.setToolTipText("Only empty rooms can be deleted.");
        // Add room button -> addRoomClicked() -> garden.addRoom(name)
        addButton.addActionListener(e -> addRoomClicked());
        // Rename room button -> renameRoomClicked() -> garden.renameRoom(room, newName)
        renameRoomButton.addActionListener(e -> renameRoomClicked());
        // Delete room button -> deleteRoomClicked() -> garden.deleteRoom(room)
        deleteRoomButton.addActionListener(e -> deleteRoomClicked());
        JPanel buttons = new JPanel(new GridLayout(3, 1, 4, 4)); // stacked, so the panel can stay narrow
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(renameRoomButton);
        buttons.add(deleteRoomButton);
        JPanel panel = cardPanel("Rooms");
        panel.add(new JScrollPane(roomList), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(200, 0));
        return panel;
    }

    // A white card with a titled edge. Rooms, Plants, and History all use one.
    private JPanel cardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(SproutTheme.CARD);
        panel.setBorder(SproutTheme.cardBorder(title));
        return panel;
    }

    private JPanel buildPlantsPanel() {
        plantTableModel = new DefaultTableModel(COLUMNS, 0);
        plantTable = new JTable(plantTableModel);
        plantTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // BEYOND CSC110: removing the cell editor makes the table read-only. Changes go through Edit Plant.
        plantTable.setDefaultEditor(Object.class, null);
        // BEYOND CSC110: a selection listener runs whenever a different row is picked.
        // Picking a plant row -> refreshHistory() -> reads plant.getCareEvents() (no Garden change)
        plantTable.getSelectionModel().addListSelectionListener(e -> plantPicked());
        styleTable(plantTable);
        plantTable.setDefaultRenderer(Object.class, new StatusCellRenderer(4)); // column 4 is Status
        setColumnWidths(plantTable, new int[] {140, 110, 100, 110, 100, 95});
        // BEYOND CSC110: a MouseAdapter runs code on mouse clicks. Double-clicking a plant row opens Edit Plant.
        plantTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editPlantClicked();
                }
            }
        });
        JPanel panel = cardPanel("Plants");
        panel.add(buildFilterBar(), BorderLayout.NORTH);
        panel.add(new JScrollPane(plantTable), BorderLayout.CENTER);
        panel.add(buildPlantButtons(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFilterBar() {
        searchField = new JTextField(12);
        roomFilterBox = new JComboBox<String>(); // filled in by refreshRoomFilter()
        statusFilterBox = new JComboBox<String>();
        statusFilterBox.addItem(ANY_STATUS);
        statusFilterBox.addItem(Plant.OVERDUE);
        statusFilterBox.addItem(Plant.DUE_TODAY);
        statusFilterBox.addItem(Plant.OK);
        // Sized for the longest choice, so "Any status" isn't cut off.
        statusFilterBox.setPrototypeDisplayValue("Any status   ");
        roomFilterBox.setPrototypeDisplayValue("Living Room    ");
        // Enter in the Search box -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        searchField.addActionListener(e -> filtersChanged());
        // Room filter -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        roomFilterBox.addActionListener(e -> filtersChanged());
        // Status filter -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        statusFilterBox.addActionListener(e -> filtersChanged());
        JButton showAllButton = new JButton("Show all");
        showAllButton.setToolTipText("Clear the search and both filters.");
        // Show all button -> showAllClicked() -> clears the filters -> refresh() -> garden.search("", null, "")
        showAllButton.addActionListener(e -> showAllClicked());
        // Two rows on purpose: in one FlowLayout row the Status dropdown wrapped out of sight at the default size.
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        searchRow.setOpaque(false);
        searchRow.add(new JLabel("Search by name:"));
        searchRow.add(searchField);
        JLabel enterHint = new JLabel("press Enter");
        enterHint.setForeground(SproutTheme.MUTED);
        searchRow.add(enterHint);
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filterRow.setOpaque(false);
        filterRow.add(new JLabel("Room:"));
        filterRow.add(roomFilterBox);
        filterRow.add(new JLabel("Status:"));
        filterRow.add(statusFilterBox);
        filterRow.add(showAllButton);
        JPanel bar = new JPanel(new GridLayout(2, 1)); // 2 rows, 1 column
        bar.setOpaque(false);
        bar.add(searchRow);
        bar.add(filterRow);
        return bar;
    }

    private JPanel buildPlantButtons() {
        waterButton = SproutTheme.primaryButton("Water Today");
        waterButton.setToolTipText("Log a watering for the selected plant on today's day.");
        JButton addButton = new JButton("Add Plant");
        editPlantButton = new JButton("Edit");
        editPlantButton.setToolTipText("Or double-click a plant.");
        deletePlantButton = new JButton("Delete");
        // Water Today button -> waterTodayClicked() -> garden.logCare(plant, WATER, today, "")
        waterButton.addActionListener(e -> waterTodayClicked());
        // Add Plant button -> addPlantClicked() -> PlantDialog -> garden.addPlant(name, room, intervalText, lastWateredText)
        addButton.addActionListener(e -> addPlantClicked());
        // Edit Plant button -> editPlantClicked() -> PlantDialog -> garden.editPlant(plant, newName, newRoom, intervalText)
        editPlantButton.addActionListener(e -> editPlantClicked());
        // Delete Plant button -> deletePlantClicked() -> confirm (D25) -> garden.deletePlant(plant)
        deletePlantButton.addActionListener(e -> deletePlantClicked());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        buttons.setOpaque(false);
        buttons.add(waterButton);
        buttons.add(addButton);
        buttons.add(editPlantButton);
        buttons.add(deletePlantButton);
        return buttons;
    }

    private JPanel buildHistoryPanel() {
        historyTableModel = new DefaultTableModel(HISTORY_COLUMNS, 0);
        historyTable = new JTable(historyTableModel);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setDefaultEditor(Object.class, null); // read-only, like the plant table
        styleTable(historyTable);
        historyTable.setFont(SproutTheme.BODY);
        setColumnWidths(historyTable, new int[] {45, 85, 170});
        // Picking a history row only turns the Delete Event button on (no Garden change)
        historyTable.getSelectionModel().addListSelectionListener(e -> updateButtons());
        logCareButton = new JButton("Log Care...");
        logCareButton.setToolTipText("Water, fertilize, or repot on any day up to today, with a note.");
        deleteEventButton = new JButton("Delete Event");
        // Log Care button -> logCareClicked() -> CareDialog -> garden.logCare(plant, type, dayText, note)
        logCareButton.addActionListener(e -> logCareClicked());
        // Delete Event button -> deleteEventClicked() -> garden.deleteCareEvent(plant, event)
        deleteEventButton.addActionListener(e -> deleteEventClicked());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        buttons.setOpaque(false);
        buttons.add(logCareButton);
        buttons.add(deleteEventButton);
        historyPanel = cardPanel("History");
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        historyPanel.add(buttons, BorderLayout.SOUTH);
        historyPanel.setPreferredSize(new Dimension(330, 0));
        return historyPanel;
    }

    // Summary bar: colored chips for each status, then care counts and the most overdue plant.
    private JPanel buildSummaryPanel() {
        overdueChip = SproutTheme.chip(SproutTheme.OVERDUE_BACKGROUND, SproutTheme.OVERDUE_TEXT);
        dueTodayChip = SproutTheme.chip(SproutTheme.DUE_BACKGROUND, SproutTheme.DUE_TEXT);
        okChip = SproutTheme.chip(SproutTheme.OK_BACKGROUND, SproutTheme.GREEN);
        typeSummaryLabel = new JLabel();
        typeSummaryLabel.setForeground(SproutTheme.MUTED);
        mostOverdueLabel = new JLabel();
        mostOverdueLabel.setFont(SproutTheme.BOLD);
        mostOverdueLabel.setForeground(SproutTheme.INK);
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.setBackground(SproutTheme.CARD);
        panel.setBorder(BorderFactory.createLineBorder(SproutTheme.LINE, 1, true));
        panel.add(overdueChip);
        panel.add(dueTodayChip);
        panel.add(okChip);
        panel.add(new JLabel("   "));
        panel.add(mostOverdueLabel);
        panel.add(new JLabel("   "));
        panel.add(typeSummaryLabel);
        return panel;
    }

    // Starting widths for each column, in order, so long names and notes aren't cut off.
    private void setColumnWidths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // Taller rows and a bold header so the tables are easier to read.
    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(SproutTheme.LINE);
        table.getTableHeader().setFont(SproutTheme.BOLD);
        table.setFillsViewportHeight(true);
    }

    // ---------- Showing the garden ----------

    // Redraws everything from Garden. Called after every change.
    // Order matters: the Room filter must be rebuilt before the table uses it to search.
    private void refresh() {
        dayLabel.setText("Today is Day " + garden.getToday());
        refreshRooms();
        refreshRoomFilter();
        refreshPlants();
        refreshHistory();
        refreshSummary();
        updateButtons();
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

    // Rebuilds the Room filter from Garden and keeps the same Room OBJECT picked (D16):
    // - a renamed room is the same object, so it stays picked and shows its new name;
    // - a deleted room isn't in Garden's list anymore, so nothing matches and it falls back to "Any room".
    private void refreshRoomFilter() {
        Room picked = roomFilterChoice(); // read it BEFORE filterRooms is replaced
        filterRooms = garden.getRooms();
        rebuildingFilter = true;
        roomFilterBox.removeAllItems();
        roomFilterBox.addItem(Garden.ANY_ROOM);
        int pickIndex = 0; // "Any room" unless the picked room is found below
        for (int i = 0; i < filterRooms.size(); i++) {
            roomFilterBox.addItem(filterRooms.get(i).getName());
            if (filterRooms.get(i) == picked) {
                pickIndex = i + 1; // +1 because item 0 is "Any room"
            }
        }
        roomFilterBox.setSelectedIndex(pickIndex);
        rebuildingFilter = false;
    }

    // Rebuilds the table from garden.search (all three filters at once) and keeps the same plant selected.
    private void refreshPlants() {
        Plant selected = selectedPlant();
        shownPlants = garden.search(searchField.getText(), roomFilterChoice(), statusFilterChoice());
        plantTableModel.setRowCount(0);
        int today = garden.getToday();
        for (Plant plant : shownPlants) {
            String[] row = {plant.getName(), plant.getRoom().getName(), countText(plant.getWaterInterval(), "day"),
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
        return countText(days, "day");
    }

    // Shows the selected plant's care events. The backwards loop puts the newest LOGGED event on top (D13).
    // shownEvents keeps the same order as the rows, so a row can be turned back into its CareEvent object.
    private void refreshHistory() {
        Plant plant = selectedPlant();
        shownEvents = new ArrayList<CareEvent>();
        historyTableModel.setRowCount(0);
        if (plant == null) {
            setHistoryTitle("History (pick a plant)");
            return;
        }
        setHistoryTitle("History: " + plant.getName());
        ArrayList<CareEvent> events = plant.getCareEvents();
        for (int i = events.size() - 1; i >= 0; i--) {
            CareEvent event = events.get(i);
            shownEvents.add(event);
            String[] row = {"" + event.getDay(), event.getType(), event.getNote()};
            historyTableModel.addRow(row);
        }
    }

    private void setHistoryTitle(String title) {
        historyPanel.setBorder(SproutTheme.cardBorder(title));
    }

    // Every number comes from Garden. The summary counts ALL plants, not just the filtered ones.
    private void refreshSummary() {
        overdueChip.setText(garden.countByStatus(Plant.OVERDUE) + " Overdue");
        dueTodayChip.setText(garden.countByStatus(Plant.DUE_TODAY) + " Due Today");
        okChip.setText(garden.countByStatus(Plant.OK) + " OK");
        mostOverdueLabel.setText("Most overdue: " + mostOverdueText());
        typeSummaryLabel.setText("Care logged: " + garden.countEventsByType(CareEvent.WATER) + " water, "
                + garden.countEventsByType(CareEvent.FERTILIZE) + " fertilize, "
                + garden.countEventsByType(CareEvent.REPOT) + " repot");
    }

    // Display only: Garden returns null when nothing is overdue.
    private String mostOverdueText() {
        Plant most = garden.getMostOverduePlant();
        if (most == null) {
            return "No plants overdue";
        }
        return most.getName() + " (" + countText(most.getDaysOverdue(garden.getToday()), "day") + " overdue)";
    }

    // Display only: "1 care event" / "2 care events", "1 day" / "2 days".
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

    // The selected CareEvent object in the History table, or null if no row is selected.
    private CareEvent selectedEvent() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return shownEvents.get(row);
    }

    // The Room picked in the Room filter, or null for "Any room" (index 0) or an empty box (-1).
    // null is exactly what garden.search expects for "any room".
    private Room roomFilterChoice() {
        int index = roomFilterBox.getSelectedIndex();
        if (index <= 0) {
            return null;
        }
        return filterRooms.get(index - 1);
    }

    // The status picked in the Status filter, or "" for "Any status" (what garden.search expects).
    private String statusFilterChoice() {
        int index = statusFilterBox.getSelectedIndex();
        if (index <= 0) {
            return "";
        }
        return statusFilterBox.getItemAt(index);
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

    // Turns buttons on only when they can work, so nobody clicks Edit with no plant picked.
    // This is a screen check, not a data rule, so it belongs here and not in Garden (D26).
    private void updateButtons() {
        boolean roomPicked = selectedRoom() != null;
        boolean plantPicked = selectedPlant() != null;
        renameRoomButton.setEnabled(roomPicked);
        deleteRoomButton.setEnabled(roomPicked);
        waterButton.setEnabled(plantPicked);
        editPlantButton.setEnabled(plantPicked);
        deletePlantButton.setEnabled(plantPicked);
        logCareButton.setEnabled(plantPicked);
        deleteEventButton.setEnabled(selectedEvent() != null);
    }

    // ---------- What each button does ----------

    // A different plant row was picked: show its history and update which buttons are on.
    private void plantPicked() {
        refreshHistory();
        updateButtons();
    }

    // The most common job in one click: a Water event for the selected plant, on today's day.
    private void waterTodayClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick a plant first.");
            return;
        }
        if (worked(garden.logCare(plant, CareEvent.WATER, "" + garden.getToday(), ""))) {
            refresh(); // same Plant object, so it stays selected and its new event shows on top
        }
    }

    // Clears the search box and both filters. Each change runs filtersChanged(), which redraws from Garden.
    private void showAllClicked() {
        searchField.setText("");
        roomFilterBox.setSelectedIndex(0);
        statusFilterBox.setSelectedIndex(0);
        refresh();
    }

    private void nextDayClicked() {
        garden.nextDay();
        refresh();
    }

    // Clicking Save on purpose is allowed even after a damaged load; after that, save-on-close is back on (D20).
    private void saveClicked() {
        if (worked(file.save(garden))) {
            loadWasDamaged = false;
            JOptionPane.showMessageDialog(this, "Saved.");
        }
    }

    // X button -> closeClicked() -> file.save(garden), unless the file was damaged at load (D20).
    // If saving fails, the user sees why, and the app still closes.
    private void closeClicked() {
        if (!loadWasDamaged) {
            worked(file.save(garden));
        }
        // BEYOND CSC110: System.exit(0) ends the program (0 means "finished normally").
        System.exit(0);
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

    // Any filter changed, so redraw. Swing also "changes" the Room filter while refreshRoomFilter refills it;
    // rebuildingFilter skips those, otherwise refresh() would call itself over and over.
    private void filtersChanged() {
        if (rebuildingFilter) {
            return;
        }
        refresh();
    }

    private void logCareClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick a plant first.");
            return;
        }
        CareDialog dialog = new CareDialog(this, garden, plant);
        dialog.setVisible(true); // waits here until the form closes
        if (dialog.wasSaved()) {
            refresh(); // the new event shows at the top of the History (D13)
        }
    }

    // Deletes the selected CareEvent OBJECT, not a row number, so the backwards order can't delete the wrong one (D13).
    private void deleteEventClicked() {
        Plant plant = selectedPlant();
        CareEvent event = selectedEvent();
        if (plant == null || event == null) {
            showError("Pick a care event in the History first.");
            return;
        }
        garden.deleteCareEvent(plant, event);
        refresh();
    }
}
