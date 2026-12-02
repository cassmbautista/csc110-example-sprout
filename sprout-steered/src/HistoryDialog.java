// The History window for one plant: every care event, newest logged on top, with Delete Event.
// Opened from the History... button. It only shows the events and passes clicks to Garden.
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// BEYOND CSC110: "extends JDialog" makes this a pop-up window (inheritance). "Modal" means the main window waits for it.
public class HistoryDialog extends JDialog {
    private static final String[] COLUMNS = {"Day", "Care", "Note"};

    private Garden garden;
    private Plant plant;
    private ArrayList<CareEvent> shownEvents; // row i of the table is shownEvents.get(i) (D13)
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;
    private JButton deleteButton;

    public HistoryDialog(JFrame owner, Garden garden, Plant plant) {
        // BEYOND CSC110: super(...) runs JDialog's constructor. "true" makes the dialog modal.
        super(owner, "History: " + plant.getName(), true);
        this.garden = garden;
        this.plant = plant;
        shownEvents = new ArrayList<CareEvent>();
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(SproutTheme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        countLabel = new JLabel();
        countLabel.setFont(SproutTheme.HEADING);
        countLabel.setForeground(SproutTheme.INK);
        content.add(countLabel, BorderLayout.NORTH);
        content.add(buildTable(), BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(content);
        refresh();
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(480, 380);
        setLocationRelativeTo(owner);
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultEditor(Object.class, null); // BEYOND CSC110: no cell editor makes the table read-only
        table.setRowHeight(28);
        table.setFont(SproutTheme.BODY);
        table.getTableHeader().setFont(SproutTheme.BOLD);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(240);
        // Picking a row only turns the Delete Event button on (no Garden change)
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        return new JScrollPane(table);
    }

    private JPanel buildButtons() {
        deleteButton = new JButton("Delete Event");
        deleteButton.setToolTipText("Logged something by mistake? Delete it. Status recalculates by itself.");
        JButton closeButton = new JButton("Close");
        // Delete Event button -> deleteClicked() -> garden.deleteCareEvent(plant, event)
        deleteButton.addActionListener(e -> deleteClicked());
        // Close button -> closes this window; the main window redraws itself after
        closeButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(deleteButton);
        buttons.add(closeButton);
        return buttons;
    }

    // Shows the plant's care events. The backwards loop puts the newest LOGGED event on top (D13).
    // shownEvents keeps the same order as the rows, so a row can be turned back into its CareEvent object.
    private void refresh() {
        ArrayList<CareEvent> events = plant.getCareEvents();
        shownEvents = new ArrayList<CareEvent>();
        tableModel.setRowCount(0);
        for (int i = events.size() - 1; i >= 0; i--) {
            CareEvent event = events.get(i);
            shownEvents.add(event);
            String[] row = {"" + event.getDay(), event.getType(), event.getNote()};
            tableModel.addRow(row);
        }
        countLabel.setText(plant.getName() + ": " + events.size() + " care events, newest first");
        updateButtons();
    }

    private void updateButtons() {
        deleteButton.setEnabled(selectedEvent() != null);
    }

    // The selected CareEvent object, or null if no row is selected.
    private CareEvent selectedEvent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return shownEvents.get(row);
    }

    // Deletes the selected CareEvent OBJECT, not a row number, so the backwards order can't delete the wrong one (D13).
    private void deleteClicked() {
        garden.deleteCareEvent(plant, selectedEvent());
        refresh();
    }
}
