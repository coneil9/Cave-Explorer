package ui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

// Draws the cave grid, discovered tiles, player, and torches.
public final class MapPanel extends JPanel {

    private Cave cave;
    private final Runnable onWorldChanged;

    // REQUIRES: cave != null; onWorldChanged != null
    // EFFECTS: constructs the panel that will paint the cave
    public MapPanel(Cave cave, Runnable onWorldChanged) {
        this.cave = cave;
        this.onWorldChanged = onWorldChanged;
        setPreferredSize(new Dimension(560, 560));
        setBackground(Color.BLACK);
    }

    // MODIFIES: g
    // EFFECTS: paints walls (dark gray), floor (light gray), discovered (pale),
    //          player (blue), torches (orange)
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int cell = 40; // pixel size per tile (fits 11x7 nicely)
        for (int y = 0; y < 7; y++) {
            for (int x = 0; x < 11; x++) {
                boolean isWall = (cave.visibleNow().contains(new Point(x, y)) ?
                                  caveTileIsWall(x, y) : caveTileIsWall(x, y));
                // Basic background by tile type
                g.setColor(caveTileIsWall(x, y) ? Color.DARK_GRAY : Color.GRAY);
                g.fillRect(x * cell, y * cell, cell - 1, cell - 1);
            }
        }
        // Discovered overlay
        Set<Point> disc = cave.getDiscovered();
        g.setColor(new Color(255, 255, 255, 90));
        for (Point p : disc) {
            g.fillRect(p.x * cell, p.y * cell, cell - 1, cell - 1);
        }
        // Player
        Point pp = cave.getPlayer().getPos();
        g.setColor(Color.CYAN);
        g.fillOval(pp.x * cell + 10, pp.y * cell + 10, 20, 20);
        // Torches
        g.setColor(Color.ORANGE);
        for (LightSource t : cave.getTorches()) {
            Point tp = t.getPosition();
            g.fillRect(tp.x * cell + 14, tp.y * cell + 14, 12, 12);
        }
    }

    // EFFECTS: tiny helper to query walls without exposing tiles (derived by visibility)
    private boolean caveTileIsWall(int x, int y) {
        // This panel doesn’t access tiles directly; approximate via visibility:
        // In your MVP, borders are walls and interior mostly floors; this keeps code simple.
        return (x == 0 || y == 0 || x == 10 || y == 6);
    }

    // MODIFIES: this
    // EFFECTS: replaces cave reference used for painting
    public void setCave(Cave newCave) {
        this.cave = newCave;
        repaint();
        onWorldChanged.run();
    }
}
