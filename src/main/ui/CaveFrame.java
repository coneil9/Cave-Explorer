package ui;

import model.Cave;
import model.Direction;
import model.Event;
import model.EventLog;
import model.Inventory;
import model.LightSource;
import model.Player;
import model.TileKind;
import persistence.CaveReader;
import persistence.CaveWriter;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JPanel;

import java.awt.event.ActionEvent;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

// Main window that holds the map, the checkpoint list, and a menu for save/load.
public final class CaveFrame extends JFrame {

    private Cave cave;
    private MapPanel mapPanel;
    private CheckpointPanel checkpointPanel;
    private JLabel status;

    // EFFECTS: constructs the window, initializes a demo cave, builds UI
    public CaveFrame() {
        super("Cave Lantern – GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        initCave();
        buildMenu();
        buildLayout();
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                printEventLogToConsole();
            }
        });
    }

    // MODIFIES: this
    // EFFECTS: creates a tiny cave (same layout as console) with starter inventory
    private void initCave() {
        TileKind W = TileKind.WALL;
        TileKind F = TileKind.FLOOR;
        int height = 18;
        int width = 30;
        TileKind[][] tiles = new TileKind[height][width];
        // outer walls;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean border = (x == 0 || y == 0 || x == width - 1 || y == height - 1);
                tiles[y][x] = border ? W : F;
            }
        }
        // a few inner walls
        for (int x = 3; x < width - 3; x += 4) {
            for (int y = 3; y < height - 3; y++) {
                tiles[y][x] = (y % 5 == 0) ? W : tiles[y][x];
            }
        }
        Inventory inv = new Inventory();
        inv.addFuel(50);
        inv.addTorch(3);
        LightSource lantern = new LightSource(true, null, 80, 40, 1, true);
        Player player = new Player(new java.awt.Point(2, 2), lantern, inv);
        cave = new Cave(tiles, player);
    }

    // MODIFIES: this
    // EFFECTS: builds a simple menubar with File → Save, Load, Exit
    private void buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.add(new JMenuItem(new AbstractAction("Save…") {
            // REQUIRES: user selects a writable path
            // MODIFIES: filesystem (writes JSON)
            // EFFECTS: saves current cave state using CaveWriter; shows dialog on error
            @Override public void actionPerformed(ActionEvent e) { 
                doSave(); 
            }
        }));
        file.add(new JMenuItem(new AbstractAction("Load…") {
            // REQUIRES: user selects a readable JSON file
            // MODIFIES: this (replaces cave)
            // EFFECTS: loads cave using CaveReader and refreshes UI; shows dialog on error
            @Override public void actionPerformed(ActionEvent e) { 
                doLoad(); 
            }
        }));
        file.addSeparator();
        file.add(new JMenuItem(new AbstractAction("Exit") {
            // EFFECTS: closes the application
            @Override public void actionPerformed(ActionEvent e) { 
                dispose(); 
            }
        }));
        bar.add(file);
        setJMenuBar(bar);
    }

    // MODIFIES: this
    // EFFECTS: creates map + checkpoints panels and lays them out
    private void buildLayout() {
        setLayout(new BorderLayout());
        mapPanel = new MapPanel(cave, this::onMovedOrChanged);
        checkpointPanel = new CheckpointPanel(cave,
                this::onAddCheckpoint, this::onFilterCheckpoints, this::onShowAllCheckpoints);
        add(buildStatusBar(), BorderLayout.NORTH);
        add(mapPanel, BorderLayout.CENTER);
        add(checkpointPanel, BorderLayout.EAST);
        add(buildMoveButtons(), BorderLayout.SOUTH);
    }

    // EFFECTS: returns a small panel with N/S/E/W move buttons
    private JComponent buildMoveButtons() {
        JPanel p = new JPanel(new FlowLayout());
        p.add(moveBtn("N", Direction.NORTH));
        p.add(moveBtn("S", Direction.SOUTH));
        p.add(moveBtn("E", Direction.EAST));
        p.add(moveBtn("W", Direction.WEST));

        JButton torch = new JButton("Place Torch");
        torch.addActionListener(e -> {
            Point here = cave.getPlayer().getPos();
            boolean ok = cave.placeTorch(here);
            JOptionPane.showMessageDialog(this, ok ? "Torch placed." : "Failed (need a torch and a FLOOR tile.");
            onMovedOrChanged();
        });
        p.add(torch);

        JButton refuel = new JButton("Refuel...");
        refuel.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(this, "Amount to spend from fuel:");
            if (s == null) {
                return;
            }
            int amt;
            try {
                amt = Integer.parseInt(s.trim()); 
            } catch (NumberFormatException ex) {
                amt = -1; 
            }
            if (amt < 0) {
                JOptionPane.showMessageDialog(this, "Enter a non-negative integer.");
                return;
            }
            boolean ok = cave.getPlayer().refuelLantern(amt);
            JOptionPane.showMessageDialog(this, ok ? "Lantern refueled." : "Not enough fuel.");
            onMovedOrChanged();
        });
        p.add(refuel);
        return p;
    }

    // EFFECTS: creates a simple status bar showing fuel, torches, time, and light
    private JComponent buildStatusBar() {
        status = new JLabel();
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        updateStatus();
        return status;
    }

    // EFFECTS: refreshes status label from current cave state
    private void updateStatus() {
        var p = cave.getPlayer();
        int fuel = p.getInventory().getFuelUnits();
        int torches = p.getInventory().getTorchCount();
        long t = cave.getTime();
        int light = p.getLantern().getIntensity();
        status.setText(String.format("Fuel: %d      Torches: %d       Time: %d      Lantern: %d", 
                fuel,torches, t, light));
    }

    // EFFECTS: helper to build a move button that moves player and refreshes UI
    private JButton moveBtn(String text, Direction d) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            if (cave.movePlayer(d)) {
                cave.tickAll();
                onMovedOrChanged();
            } else {
                JOptionPane.showMessageDialog(this, "Blocked.", "Move", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return b;
    }

    // MODIFIES: this
    // EFFECTS: refresh callbacks when world state changes (repaint + list refresh)
    private void onMovedOrChanged() {
        mapPanel.repaint();
        checkpointPanel.refreshList();
        updateStatus();
    }

    // MODIFIES: cave
    // EFFECTS: asks user for name; tries to add checkpoint; refreshes UI; shows message on result
    private void onAddCheckpoint() {
        String name = JOptionPane.showInputDialog(this, "Checkpoint name:");
        if (name == null) {
            return;
        }
        boolean ok = cave.addCheckpoint(name.trim());
        JOptionPane.showMessageDialog(this, ok ? "Checkpoint added." :
                "Failed: need visited tile and unique name.");
        onMovedOrChanged();
    }

    // MODIFIES: checkpointPanel
    // EFFECTS: prompts user for filter text; shows only matching checkpoints
    private void onFilterCheckpoints() {
        String txt = JOptionPane.showInputDialog(this, "Filter by name contains:");
        if (txt == null) {
            return;
        }
        checkpointPanel.applyFilter(txt.trim());
    }

    // MODIFIES: checkpointPanel
    // EFFECTS: clears filter; shows all checkpoints
    private void onShowAllCheckpoints() {
        checkpointPanel.clearFilter();
    }

    // EFFECTS: prints all model events to the console (called on window closing).
    private void printEventLogToConsole() {
        System.out.println("=== Event Log (this session) ===");
        for (Event ev : EventLog.getInstance()) {
            System.out.println(ev.toString());
        }
        System.out.println("=== End Event Log ===");
    }

    // MODIFIES: filesystem
    // EFFECTS: opens a file chooser rooted at ./data and writes JSON via CaveWriter
    private void doSave() {
        JFileChooser fc = new JFileChooser(new File("./data"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            String path = f.getPath().endsWith(".json") ? f.getPath() : f.getPath() + ".json";
            try {
                new CaveWriter(path).write(cave);
                JOptionPane.showMessageDialog(this, "Saved to " + path);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // MODIFIES: this
    // EFFECTS: opens a file chooser rooted at ./data, reads JSON, replaces cave, refreshes UI
    private void doLoad() {
        JFileChooser fc = new JFileChooser(new File("./data"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                cave = new CaveReader(fc.getSelectedFile().getPath()).read();
                mapPanel.setCave(cave);
                checkpointPanel.setCave(cave);
                onMovedOrChanged();
                JOptionPane.showMessageDialog(this, "Loaded.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
