// The main Sprout window: day bar on top, then the plants (search, filters, table, care buttons), then the Summary.
// Rooms and a plant's History open in their own windows (RoomsDialog, HistoryDialog) only when you ask for them.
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
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

// BEYOND CSC110: "extends JFrame" means MainWindow IS a window and gets all of JFrame's methods (inheritance).
public class MainWindow extends JFrame {
    private static final String[] COLUMNS = {"Name", "Room", "Water every", "Last watered", "Status", "Overdue by"};
    private static final String ANY_STATUS = "Any status";

    private Garden garden;
    private SproutFile file;
    private boolean loadWasDamaged;           // true = don't save on close, so a damaged file isn't overwritten (D20)
    private ArrayList<Plant> shownPlants;     // row i of the table is shownPlants.get(i) (D16)
    private ArrayList<Room> filterRooms;      // Room filter item i is filterRooms.get(i - 1); item 0 is "Any room"
    private boolean rebuildingFilter;         // true while refresh() refills the Room filter (see filtersChanged)

    private JLabel dayLabel;
    private JTextField searchField;
    private JComboBox<String> roomFilterBox;
    private JComboBox<String> statusFilterBox;
    private DefaultTableModel plantTableModel;
    private JTable plantTable;
    private JPanel plantsPanel;
    private JLabel emptyHint;              // shown above the table when no plants are showing
    private JLabel overdueChip;
    private JLabel dueTodayChip;
    private JLabel okChip;
    private JLabel typeSummaryLabel;
    private JLabel mostOverdueLabel;

    // Buttons that only make sense when plants are picked (see updateButtons).
    private JButton waterButton;
    private JButton logCareButton;
    private JButton historyButton;
    private JButton editPlantButton;
    private JButton deletePlantButton;

    public MainWindow(Garden garden, SproutFile file) {
        this.garden = garden;
        this.file = file;
        loadWasDamaged = file.isDamaged();
        shownPlants = new ArrayList<Plant>();
        filterRooms = new ArrayList<Room>();
        rebuildingFilter = false;
        setTitle("Sprout: plant care tracker");
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(SproutTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        content.add(buildDayBar(), BorderLayout.NORTH);
        content.add(buildPlantsPanel(), BorderLayout.CENTER);
        content.add(buildSummaryPanel(), BorderLayout.SOUTH);
        setContentPane(content);
        refresh();
        setSize(1000, 640);
        setMinimumSize(new Dimension(900, 520));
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

    // Top bar: the app name on the left, today's day with Next Day in the middle, Rooms and Save on the right.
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
        JButton roomsButton = new JButton("Rooms...");
        roomsButton.setToolTipText("Add, rename, or delete rooms.");
        // Rooms button -> roomsClicked() -> RoomsDialog -> garden.addRoom / renameRoom / deleteRoom
        roomsButton.addActionListener(e -> roomsClicked());
        JButton saveButton = new JButton("Save");
        saveButton.setToolTipText("Save now. Sprout also saves when you close the window.");
        // Save button -> saveClicked() -> file.save(garden)
        saveButton.addActionListener(e -> saveClicked());
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        middle.setOpaque(false);
        middle.add(dayLabel);
        middle.add(nextDayButton);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(roomsButton);
        right.add(saveButton);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(title, BorderLayout.WEST);
        bar.add(middle, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildPlantsPanel() {
        plantTableModel = new DefaultTableModel(COLUMNS, 0);
        plantTable = new JTable(plantTableModel);
        // Several rows can be picked at once (Shift-click or Ctrl/Cmd-click), so Water Today can water them together.
        plantTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        // BEYOND CSC110: removing the cell editor makes the table read-only. Changes go through Edit.
        plantTable.setDefaultEditor(Object.class, null);
        // BEYOND CSC110: a selection listener runs whenever the picked rows change.
        // Picking plants only changes which buttons are on (no Garden change)
        plantTable.getSelectionModel().addListSelectionListener(e -> updateButtons());
        plantTable.setRowHeight(28);
        plantTable.setShowVerticalLines(false);
        plantTable.setGridColor(SproutTheme.LINE);
        plantTable.getTableHeader().setFont(SproutTheme.BOLD);
        plantTable.setFillsViewportHeight(true);
        plantTable.setDefaultRenderer(Object.class, new StatusCellRenderer(4)); // column 4 is Status
        setColumnWidths(new int[] {150, 120, 100, 110, 100, 95});
        // BEYOND CSC110: a MouseAdapter runs code on mouse clicks. Double-clicking a plant row opens Edit.
        plantTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editPlantClicked();
                }
            }
        });
        emptyHint = new JLabel();
        emptyHint.setFont(SproutTheme.BOLD);
        emptyHint.setForeground(SproutTheme.DUE_TEXT);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(buildFilterBar(), BorderLayout.NORTH);
        top.add(emptyHint, BorderLayout.SOUTH);
        plantsPanel = new JPanel(new BorderLayout(6, 6));
        plantsPanel.setBackground(SproutTheme.CARD);
        plantsPanel.setBorder(SproutTheme.cardBorder("Plants"));
        plantsPanel.add(top, BorderLayout.NORTH);
        plantsPanel.add(new JScrollPane(plantTable), BorderLayout.CENTER);
        plantsPanel.add(buildPlantButtons(), BorderLayout.SOUTH);
        return plantsPanel;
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
        // BEYOND CSC110: a DocumentListener runs every time the text in the box changes, so search works as you type.
        // Typing in the Search box -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filtersChanged();
            }

            public void removeUpdate(DocumentEvent e) {
                filtersChanged();
            }

            public void changedUpdate(DocumentEvent e) {
                filtersChanged();
            }
        });
        // Room filter -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        roomFilterBox.addActionListener(e -> filtersChanged());
        // Status filter -> filtersChanged() -> refresh() -> garden.search(text, room, status)
        statusFilterBox.addActionListener(e -> filtersChanged());
        JButton showAllButton = new JButton("Show all");
        showAllButton.setToolTipText("Clear the search and both filters.");
        // Show all button -> showAllClicked() -> clears the filters -> refresh() -> garden.search("", null, "")
        showAllButton.addActionListener(e -> showAllClicked());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        bar.setOpaque(false);
        bar.add(new JLabel("Search by name:"));
        bar.add(searchField);
        bar.add(new JLabel("   Show room:"));
        bar.add(roomFilterBox);
        bar.add(new JLabel("Status:"));
        bar.add(statusFilterBox);
        bar.add(showAllButton);
        return bar;
    }

    // Two rows of buttons: caring for the picked plants on top, changing the plant list underneath.
    private JPanel buildPlantButtons() {
        waterButton = SproutTheme.primaryButton("Water Today");
        waterButton.setToolTipText("Log a watering on today's day for every picked plant.");
        logCareButton = new JButton("Log Care...");
        logCareButton.setToolTipText("Fertilize, repot, or water on an earlier day, with a note.");
        historyButton = new JButton("History...");
        historyButton.setToolTipText("See or delete this plant's care events.");
        JButton addButton = new JButton("Add Plant");
        editPlantButton = new JButton("Edit");
        editPlantButton.setToolTipText("Or double-click a plant.");
        deletePlantButton = new JButton("Delete");
        // Water Today button -> waterTodayClicked() -> garden.waterToday(pickedPlants)
        waterButton.addActionListener(e -> waterTodayClicked());
        // Log Care button -> logCareClicked() -> CareDialog -> garden.logCare(plant, type, dayText, note)
        logCareButton.addActionListener(e -> logCareClicked());
        // History button -> historyClicked() -> HistoryDialog -> garden.deleteCareEvent(plant, event)
        historyButton.addActionListener(e -> historyClicked());
        // Add Plant button -> addPlantClicked() -> PlantDialog -> garden.addPlant(name, room, intervalText, lastWateredText)
        addButton.addActionListener(e -> addPlantClicked());
        // Edit button -> editPlantClicked() -> PlantDialog -> garden.editPlant(plant, newName, newRoom, intervalText)
        editPlantButton.addActionListener(e -> editPlantClicked());
        // Delete button -> deletePlantClicked() -> confirm (D25) -> garden.deletePlant(plant)
        deletePlantButton.addActionListener(e -> deletePlantClicked());
        JLabel careLabel = new JLabel("Care:");
        careLabel.setFont(SproutTheme.BOLD);
        JLabel tip = new JLabel("   Tip: Shift-click or Ctrl/Cmd-click to pick several plants.");
        tip.setForeground(SproutTheme.MUTED);
        JPanel careRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        careRow.setOpaque(false);
        careRow.add(careLabel);
        careRow.add(waterButton);
        careRow.add(logCareButton);
        careRow.add(historyButton);
        careRow.add(tip);
        JLabel plantsLabel = new JLabel("Plants:");
        plantsLabel.setFont(SproutTheme.BOLD);
        JPanel plantRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        plantRow.setOpaque(false);
        plantRow.add(plantsLabel);
        plantRow.add(addButton);
        plantRow.add(editPlantButton);
        plantRow.add(deletePlantButton);
        JPanel rows = new JPanel(new GridLayout(2, 1)); // 2 rows, 1 column
        rows.setOpaque(false);
        rows.add(careRow);
        rows.add(plantRow);
        return rows;
    }

    // Summary bar: colored chips for each status, then the most overdue plant and care counts.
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

    // Starting widths for each column, in order, so long names aren't cut off.
    private void setColumnWidths(int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            plantTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ---------- Showing the garden ----------

    // Redraws everything from Garden. Called after every change.
    // Order matters: the Room filter must be rebuilt before the table uses it to search.
    private void refresh() {
        dayLabel.setText("Today is Day " + garden.getToday());
        refreshRoomFilter();
        refreshPlants();
        refreshSummary();
        updateButtons();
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

    // Rebuilds the table from garden.search (all three filters at once) and keeps the same plants picked.
    private void refreshPlants() {
        ArrayList<Plant> picked = selectedPlants();
        shownPlants = garden.search(searchField.getText(), roomFilterChoice(), statusFilterChoice());
        plantTableModel.setRowCount(0);
        int today = garden.getToday();
        for (Plant plant : shownPlants) {
            String[] row = {plant.getName(), plant.getRoom().getName(), countText(plant.getWaterInterval(), "day"),
                    lastWateredText(plant), plant.getStatus(today), daysOverdueText(plant, today)};
            plantTableModel.addRow(row);
        }
        for (Plant plant : picked) {
            selectPlant(plant);
        }
        refreshPlantsTitle();
    }

    // Says how many plants are showing, and what to do when none are (first run, or filters hide everything).
    private void refreshPlantsTitle() {
        int total = garden.getPlants().size();
        int showing = shownPlants.size();
        if (showing == total) {
            plantsPanel.setBorder(SproutTheme.cardBorder("Plants (" + total + ")"));
        } else {
            plantsPanel.setBorder(SproutTheme.cardBorder("Plants: showing " + showing + " of " + total));
        }
        if (total == 0) {
            emptyHint.setText("  No plants yet. Click Add Plant to start (it will ask for a room first if you have none).");
        } else if (showing == 0) {
            emptyHint.setText("  No plants match the search and filters. Click Show all to see every plant.");
        } else {
            emptyHint.setText("");
        }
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

    // Turns buttons on only when they can work. Water Today works on any number of picked plants;
    // the rest need exactly one. This is a screen check, not a data rule, so it belongs here (D26).
    private void updateButtons() {
        int count = selectedPlants().size();
        waterButton.setEnabled(count > 0);
        if (count > 1) {
            waterButton.setText("Water " + count + " Today");
        } else {
            waterButton.setText("Water Today");
        }
        boolean onePicked = count == 1;
        logCareButton.setEnabled(onePicked);
        historyButton.setEnabled(onePicked);
        editPlantButton.setEnabled(onePicked);
        deletePlantButton.setEnabled(onePicked);
    }

    // ---------- Selection: turning row numbers into objects, and back (D16) ----------

    // The one picked Plant object, or null if zero or several rows are picked.
    private Plant selectedPlant() {
        ArrayList<Plant> picked = selectedPlants();
        if (picked.size() != 1) {
            return null;
        }
        return picked.get(0);
    }

    // Every picked Plant object, in table order.
    private ArrayList<Plant> selectedPlants() {
        ArrayList<Plant> picked = new ArrayList<Plant>();
        int[] rows = plantTable.getSelectedRows();
        for (int row : rows) {
            picked.add(shownPlants.get(row));
        }
        return picked;
    }

    // Adds this plant's row to the picked rows (if it's still showing).
    private void selectPlant(Plant plant) {
        for (int i = 0; i < shownPlants.size(); i++) {
            if (shownPlants.get(i) == plant) {
                plantTable.addRowSelectionInterval(i, i);
            }
        }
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

    // ---------- What each button does ----------

    private void nextDayClicked() {
        garden.nextDay();
        refresh();
    }

    // Opens the Rooms window. When it closes, redraw: a renamed room shows its new name everywhere.
    private void roomsClicked() {
        RoomsDialog dialog = new RoomsDialog(this, garden);
        dialog.setVisible(true); // waits here until the window closes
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

    // Waters every picked plant on today's day. Garden does the work, so the rules are the same as one at a time.
    private void waterTodayClicked() {
        if (worked(garden.waterToday(selectedPlants()))) {
            refresh(); // same Plant objects, so they stay picked and turn OK
        }
    }

    private void logCareClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick one plant first.");
            return;
        }
        CareDialog dialog = new CareDialog(this, garden, plant);
        dialog.setVisible(true); // waits here until the form closes
        if (dialog.wasSaved()) {
            refresh();
        }
    }

    private void historyClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick one plant first.");
            return;
        }
        HistoryDialog dialog = new HistoryDialog(this, garden, plant);
        dialog.setVisible(true); // waits here until the window closes
        refresh(); // a deleted event can change the plant's status
    }

    // Clears the search box and both filters. The dropdown changes run filtersChanged(); refresh() catches the search box.
    private void showAllClicked() {
        searchField.setText("");
        roomFilterBox.setSelectedIndex(0);
        statusFilterBox.setSelectedIndex(0);
        refresh();
    }

    // Every plant needs a room, so with no rooms yet, explain why and open the Rooms window first.
    private void addPlantClicked() {
        if (garden.getRooms().size() == 0) {
            JOptionPane.showMessageDialog(this, "Every plant lives in a room. Add a room first, then click Done.");
            roomsClicked();
            if (garden.getRooms().size() == 0) {
                return; // they closed the Rooms window without adding one
            }
        }
        PlantDialog dialog = new PlantDialog(this, garden, null);
        dialog.setVisible(true); // waits here until the form closes
        if (dialog.wasSaved()) {
            refresh();
            ArrayList<Plant> plants = garden.getPlants();
            plantTable.clearSelection();
            selectPlant(plants.get(plants.size() - 1)); // Garden adds new plants to the end of its list
        }
    }

    private void editPlantClicked() {
        Plant plant = selectedPlant();
        if (plant == null) {
            showError("Pick one plant first.");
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
            showError("Pick one plant first.");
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
}
