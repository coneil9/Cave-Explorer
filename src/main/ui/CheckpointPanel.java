package ui;

import model.Cave;
import model.Checkpoint;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

// Shows all checkpoints and exposes Add / Filter / Show All actions.
public final class CheckpointPanel extends JPanel {

    private Cave cave;
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);

    private final Runnable onAdd;
    private final Runnable onFilter;
    private final Runnable onShowAll;

    // REQUIRES: cave != null; all callbacks non-null
    // EFFECTS: builds the right-hand panel that lists checkpoints
    public CheckpointPanel(Cave cave, Runnable onAdd, Runnable onFilter, Runnable onShowAll) {
        this.cave = cave;
        this.onAdd = onAdd;
        this.onFilter = onFilter;
        this.onShowAll = onShowAll;
        setLayout(new BorderLayout());
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
        setPreferredSize(new Dimension(260, 560));
        refreshList();
    }

    // EFFECTS: builds Add / Filter / Show All buttons
    private JComponent buildButtons() {
        JPanel p = new JPanel(new GridLayout(1, 3, 5, 5));
        JButton add = new JButton("Add");
        JButton filter = new JButton("Filter…");
        JButton showAll = new JButton("Show All");
        add.addActionListener(e -> onAdd.run());
        filter.addActionListener(e -> onFilter.run());
        showAll.addActionListener(e -> onShowAll.run());
        p.add(add); 
        p.add(filter); 
        p.add(showAll);
        return p;
    }

    // MODIFIES: model
    // EFFECTS: reloads the list from the cave (all checkpoints)
    public void refreshList() {
        model.clear();
        for (Checkpoint c : cave.listCheckpoints()) {
            model.addElement(c.getName() + " @ (" + c.getPosition().x + "," + c.getPosition().y + ")");
        }
    }

    // MODIFIES: this
    // EFFECTS: narrows the list to checkpoint names containing 'txt' (case-insensitive)
    public void applyFilter(String txt) {
        String needle = txt.toLowerCase();
        model.clear();
        List<Checkpoint> filtered = cave.listCheckpoints().stream()
                .filter(c -> c.getName().toLowerCase().contains(needle))
                .collect(Collectors.toList());
        for (Checkpoint c : filtered) {
            model.addElement(c.getName() + " @ (" + c.getPosition().x + "," + c.getPosition().y + ")");
        }
    }

    // MODIFIES: this
    // EFFECTS: clears any filter (shows all)
    public void clearFilter() {
        refreshList();
    }

    // MODIFIES: this
    // EFFECTS: swaps to a newly-loaded cave and refreshes the list
    public void setCave(Cave newCave) {
        this.cave = newCave;
        refreshList();
    }
}
