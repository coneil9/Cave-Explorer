package ui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

// Draws the cave grid, discovered tiles, player, and torches.
public final class MapPanel extends JPanel {

    private static final int MIN_CELL = 10;
    private static final Color WALL_COLOUR = new Color(60, 60, 60);
    private static final Color FLOOR_COLOUR = new Color(140, 140, 140);
    private static final Color DIM_OVERLAY = new Color(0, 0, 0, 160);
    private static final Color TORCH_COLOUR = new Color(255, 150, 0);
    private static final Color PLAYER_BODY = new Color(0, 220, 220);
    private static final Color PLAYER_OUTLINE = Color.BLACK;
    private static final Color FLAG_COLOUR = new Color(220, 40, 40);

    private Cave cave;
    private final Runnable onWorldChanged;

    // REQUIRES: cave != null; onWorldChanged != null
    // EFFECTS: constructs the panel that will paint the cave
    public MapPanel(Cave cave, Runnable onWorldChanged) {
        this.cave = cave;
        this.onWorldChanged = onWorldChanged;
        setPreferredSize(new Dimension(840, 560));
        setBackground(Color.BLACK);
    }

    // MODIFIES: g
    // EFFECTS: paints walls (dark gray), floor (light gray), discovered (pale),
    //          player (blue), torches (orange)
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int cell = cellSize();
        Set<Point> visible = cave.visibleNow();

        drawTiles(g2, cell, visible);
        drawTorches(g2, cell);
        drawFlags(g2, cell);
        drawPlayer(g2, cell);
        g2.dispose();
    }
        
    // MODIFIES: this
    // EFFECTS: replaces cave reference used for painting
    public void setCave(Cave newCave) {
        this.cave = newCave;
        repaint();
        onWorldChanged.run();
    }

    // EFFECTS: returns square pixel size per cell that fits the panel.
    private int cellSize() {
        int w = cave.getWidth();
        int h = cave.getHeight();
        int byWidth = Math.max(MIN_CELL, getWidth() / Math.max(1, w));
        int byHeight = Math.max(MIN_CELL, getHeight() / Math.max(1, h));
        return Math.min(byWidth, byHeight);
    }

    // MODIFIES: g2
    // EFFECTS: draws walls/floor and dims non-visibile tiles.
    private void drawTiles(Graphics2D g2, int cell, Set<Point> visible) {
        int w = cave.getWidth();
        int h = cave.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                TileKind tileKind = cave.tileAt(x, y);
                g2.setColor(tileKind == TileKind.WALL ? WALL_COLOUR : FLOOR_COLOUR);
                fillCell(g2, x, y, cell);
                if (!visible.contains(new Point(x, y))) {
                    g2.setColor(DIM_OVERLAY);
                    fillCell(g2, x, y, cell);
                }
            }
        }
    }

    // MODIFES: g2
    // EFFECTS: draws orange squares where torches are placed.
    private void drawTorches(Graphics2D g2, int cell) {
        g2.setColor(TORCH_COLOUR);
        for (LightSource t: cave.getTorches()) {
            Point p = t.getPosition();
            int s = Math.max(6, cell / 3);
            int px = p.x * cell + (cell - s) / 2;
            int py = p.y * cell + (cell - s) / 2;
            g2.fillRect(px, py, s, s);
        }
    }

    // MODIFIES: g2
    // EFFECTS: draws red triangular flags at checkpoint tiles
    private void drawFlags(Graphics2D g2, int cell) {
        g2.setColor(FLAG_COLOUR);
        for (Checkpoint c : cave.listCheckpoints()) {
            Point p = c.getPosition();
            int px = p.x * cell;
            int py = p.y * cell;
            int s = Math.max(8, cell / 2);
            int[] xs = {px + cell / 4, px + cell / 4, px + cell / 4 + s};
            int[] ys = {py + cell / 4, py + cell / 4 + s, py + cell / 4 + s / 2};
            g2.fillPolygon(xs, ys, 3);
        }
    }

    // MODIFIES: g2
    // EFFECTS: draws a cyan diamond for the player with black outline.
    private void drawPlayer(Graphics2D g2, int cell) {
        Point pp = cave.getPlayer().getPos();
        int cx = pp.x * cell + cell / 2;
        int cy = pp.y * cell + cell / 2;
        int r = cell / 3;
        int[] xs = {cx, cx + r, cx, cx - r};
        int[] ys = {cy - r, cy, cy + r, cy};
        g2.setColor(PLAYER_BODY);
        g2.fillPolygon(xs, ys, 4);
        g2.setColor(PLAYER_OUTLINE);
        g2.drawPolygon(xs, ys, 4);
    }

    // MODIFES: g2
    // EFFECTS: filles the cell rectangle (with a 1px gutter)
    private void fillCell(Graphics2D g2, int x, int y, int cell) {
        g2.fillRect(x * cell, y * cell, cell - 1, cell - 1);
    }    
}
