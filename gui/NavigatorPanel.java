package com.algohub.gui;

import com.algohub.dsa.CityGraph;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

import static com.algohub.gui.UITheme.*;

/**
 * City Navigator Panel — DSA: Graph + Dijkstra's Shortest Path Algorithm
 *
 * Real-world scenario: GPS/Maps navigation.
 * The user selects a source and destination city.
 * Dijkstra's algorithm finds the shortest route and the canvas highlights it.
 */
public class NavigatorPanel extends JPanel {

    private final CityGraph graph;
    private List<Integer>   shortestPath  = new ArrayList<>();
    private Set<String>     pathEdgeSet   = new HashSet<>();
    private int             srcIdx        = 0;
    private int             dstIdx        = 4;
    private GraphCanvas     canvas;

    private JLabel resultLabel;
    private JLabel pathLabel;
    private JComboBox<String> srcBox, dstBox;

    public NavigatorPanel() {
        graph = new CityGraph(CityGraph.DEFAULT_CITIES, CityGraph.DEFAULT_EDGES);
        setBackground(BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(emptyBorder(20, 20, 20, 20));

        // ── Title ────────────────────────────────────────────────────────
        JPanel titleBar = panel(BG);
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.X_AXIS));
        titleBar.add(label("🗺️", FONT_TITLE, TEXT));
        titleBar.add(label("  City Navigator  ", FONT_TITLE, TEXT));
        titleBar.add(label("— Graph + Dijkstra's Algorithm", new Font("Segoe UI", Font.ITALIC, 14), TEXT_MUTED));

        // ── Control Bar ───────────────────────────────────────────────────
        JPanel controls = panel(SURFACE);
        controls.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 10));
        controls.setBorder(emptyBorder(4, 10, 4, 10));

        String[] cities = graph.getCityNames();
        srcBox = UITheme.comboBox(cities);
        dstBox = UITheme.comboBox(cities);
        srcBox.setPreferredSize(new Dimension(140, 32));
        dstBox.setPreferredSize(new Dimension(140, 32));
        srcBox.setSelectedIndex(0);
        dstBox.setSelectedIndex(4);

        JButton findBtn = button(" ▶  Find Shortest Path ", ACCENT, Color.WHITE);
        findBtn.addActionListener(e -> findPath());

        JButton resetBtn = button("  ✕ Reset  ", CARD, TEXT_MUTED);
        resetBtn.addActionListener(e -> {
            shortestPath.clear(); pathEdgeSet.clear();
            resultLabel.setText("Select source & destination, then click Find.");
            pathLabel.setText("");
            canvas.repaint();
        });

        controls.add(label("From:", FONT_BODY, TEXT_MUTED));
        controls.add(srcBox);
        controls.add(label("  To:", FONT_BODY, TEXT_MUTED));
        controls.add(dstBox);
        controls.add(findBtn);
        controls.add(resetBtn);

        // ── Graph Canvas ──────────────────────────────────────────────────
        canvas = new GraphCanvas();
        canvas.setBackground(SURFACE);

        // ── Result Bar ────────────────────────────────────────────────────
        JPanel resultBar = panel(CARD);
        resultBar.setLayout(new BoxLayout(resultBar, BoxLayout.Y_AXIS));
        resultBar.setBorder(emptyBorder(10, 16, 10, 16));
        resultLabel = label("Select source & destination, then click Find.", FONT_BODY, TEXT_MUTED);
        pathLabel   = label("", new Font("Consolas", Font.BOLD, 13), ACCENT2);
        resultBar.add(resultLabel);
        resultBar.add(Box.createVerticalStrut(4));
        resultBar.add(pathLabel);

        // ── Legend ────────────────────────────────────────────────────────
        JPanel legend = panel(SURFACE);
        legend.setLayout(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        legend.add(legendItem("City Node", ACCENT));
        legend.add(legendItem("Road", TEXT_MUTED));
        legend.add(legendItem("Shortest Path", WARNING));
        legend.add(legendItem("Source", SUCCESS));
        legend.add(legendItem("Destination", DANGER));

        JPanel south = panel(BG);
        south.setLayout(new BorderLayout());
        south.add(resultBar, BorderLayout.CENTER);
        south.add(legend, BorderLayout.SOUTH);

        JPanel topBar = panel(BG);
        topBar.setLayout(new BorderLayout());
        topBar.add(titleBar, BorderLayout.NORTH);
        topBar.add(controls, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(canvas,  BorderLayout.CENTER);
        add(south,   BorderLayout.SOUTH);

        // Draw initial state
        findPath();
    }

    private void findPath() {
        srcIdx = srcBox.getSelectedIndex();
        dstIdx = dstBox.getSelectedIndex();

        if (srcIdx == dstIdx) {
            resultLabel.setText("⚠️  Source and destination must be different.");
            pathLabel.setText("");
            shortestPath.clear(); pathEdgeSet.clear();
            canvas.repaint();
            return;
        }

        int[][] result = graph.dijkstra(srcIdx);
        int[] dist = result[0];
        int[] prev = result[1];

        if (dist[dstIdx] == Integer.MAX_VALUE) {
            resultLabel.setText("❌  No path found between selected cities.");
            pathLabel.setText("");
            return;
        }

        shortestPath = graph.getPath(prev, dstIdx);
        pathEdgeSet.clear();
        for (int i = 0; i < shortestPath.size() - 1; i++) {
            int u = shortestPath.get(i), v = shortestPath.get(i + 1);
            pathEdgeSet.add(edgeKey(u, v));
        }

        // Build path string
        StringBuilder pathStr = new StringBuilder("Path:  ");
        for (int i = 0; i < shortestPath.size(); i++) {
            pathStr.append(graph.getCityName(shortestPath.get(i)));
            if (i < shortestPath.size() - 1) {
                int u = shortestPath.get(i), v = shortestPath.get(i + 1);
                pathStr.append("  →[").append(graph.getWeight(u, v)).append(" km]→  ");
            }
        }

        resultLabel.setText("✅  Shortest distance: " + dist[dstIdx] + " km");
        resultLabel.setForeground(SUCCESS);
        pathLabel.setText(pathStr.toString());

        canvas.repaint();
    }

    private String edgeKey(int u, int v) {
        return Math.min(u,v) + "-" + Math.max(u,v);
    }

    // ── Inner Canvas ──────────────────────────────────────────────────────
    private class GraphCanvas extends JPanel {

        private static final int NODE_R = 26;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int[][] pos  = CityGraph.POSITIONS;
            int[][] adj  = graph.getAdjMatrix();
            int n        = graph.getNumCities();

            // Scale positions to canvas size
            double scaleX = (double) getWidth()  / 760;
            double scaleY = (double) getHeight()  / 530;

            int[][] spos = new int[n][2];
            for (int i = 0; i < n; i++) {
                spos[i][0] = (int)(pos[i][0] * scaleX);
                spos[i][1] = (int)(pos[i][1] * scaleY);
            }

            // Draw all edges
            for (int u = 0; u < n; u++) {
                for (int v = u + 1; v < n; v++) {
                    if (adj[u][v] == 0) continue;
                    boolean isPath = pathEdgeSet.contains(edgeKey(u, v));
                    if (isPath) {
                        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.setColor(WARNING);
                    } else {
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.setColor(BORDER);
                    }
                    g2.drawLine(spos[u][0], spos[u][1], spos[v][0], spos[v][1]);

                    // Weight label at midpoint
                    int mx = (spos[u][0] + spos[v][0]) / 2;
                    int my = (spos[u][1] + spos[v][1]) / 2;
                    g2.setFont(FONT_SMALL);
                    g2.setColor(isPath ? WARNING : TEXT_MUTED);
                    g2.drawString(adj[u][v] + "km", mx - 12, my - 4);
                }
            }

            // Draw arrow on path edges
            if (!shortestPath.isEmpty()) {
                for (int i = 0; i < shortestPath.size() - 1; i++) {
                    int u = shortestPath.get(i), v = shortestPath.get(i+1);
                    drawArrow(g2, spos[u][0], spos[u][1], spos[v][0], spos[v][1], WARNING);
                }
            }

            // Draw nodes
            for (int i = 0; i < n; i++) {
                int cx = spos[i][0], cy = spos[i][1];

                Color nodeColor;
                if (!shortestPath.isEmpty() && i == shortestPath.get(0)) {
                    nodeColor = SUCCESS;
                } else if (!shortestPath.isEmpty() && i == shortestPath.get(shortestPath.size()-1)) {
                    nodeColor = DANGER;
                } else if (shortestPath.contains(i)) {
                    nodeColor = WARNING;
                } else {
                    nodeColor = ACCENT;
                }

                // Glow
                g2.setColor(new Color(nodeColor.getRed(), nodeColor.getGreen(), nodeColor.getBlue(), 50));
                g2.fillOval(cx - NODE_R - 6, cy - NODE_R - 6, (NODE_R+6)*2, (NODE_R+6)*2);

                // Node fill
                g2.setColor(CARD);
                g2.fillOval(cx - NODE_R, cy - NODE_R, NODE_R*2, NODE_R*2);
                g2.setColor(nodeColor);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - NODE_R, cy - NODE_R, NODE_R*2, NODE_R*2);

                // City name
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(nodeColor);
                FontMetrics fm = g2.getFontMetrics();
                String name = graph.getCityName(i);
                // Abbreviate for display
                if (name.length() > 8) name = name.substring(0, 7) + ".";
                g2.drawString(name, cx - fm.stringWidth(name)/2, cy + 4);

                // Index label
                g2.setFont(FONT_SMALL);
                g2.setColor(TEXT_MUTED);
                g2.drawString("" + i, cx + NODE_R + 4, cy - NODE_R + 8);
            }

            // Legend for src/dst
            if (!shortestPath.isEmpty()) {
                g2.setFont(FONT_BODY);
                g2.setColor(SUCCESS);
                g2.drawString("● Source: " + graph.getCityName(srcIdx), 12, getHeight() - 30);
                g2.setColor(DANGER);
                g2.drawString("● Dest: " + graph.getCityName(dstIdx), 12, getHeight() - 12);
            }
        }

        private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, Color c) {
            double angle = Math.atan2(y2 - y1, x2 - x1);
            int mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
            int ar = 10;
            int ax1 = (int)(mx - ar * Math.cos(angle - Math.PI/7));
            int ay1 = (int)(my - ar * Math.sin(angle - Math.PI/7));
            int ax2 = (int)(mx - ar * Math.cos(angle + Math.PI/7));
            int ay2 = (int)(my - ar * Math.sin(angle + Math.PI/7));
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(mx, my, ax1, ay1);
            g2.drawLine(mx, my, ax2, ay2);
        }
    }

    private JLabel legendItem(String text, Color color) {
        JLabel l = label("● " + text, FONT_SMALL, color);
        return l;
    }
}
