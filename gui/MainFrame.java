package com.algohub.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import static com.algohub.gui.UITheme.*;

/**
 * Main Application Window.
 * Sidebar on the left with navigation buttons; content panel on the right uses CardLayout.
 */
public class MainFrame extends JFrame {

    private static final String PANEL_EMERGENCY  = "EMERGENCY";
    private static final String PANEL_NAVIGATOR  = "NAVIGATOR";
    private static final String PANEL_LIBRARY    = "LIBRARY";
    private static final String PANEL_SORT        = "SORT";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     contentPanel;
    private       JButton    activeButton;

    public MainFrame() {
        setTitle("AlgoHub — DSA Real-World Desktop App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        UITheme.applyGlobalDefaults();
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        // ── Sidebar ───────────────────────────────────────────────────────
        JPanel sidebar = buildSidebar();

        // ── Content Area ─────────────────────────────────────────────────
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG);
        contentPanel.add(new EmergencyPanel(), PANEL_EMERGENCY);
        contentPanel.add(new NavigatorPanel(), PANEL_NAVIGATOR);
        contentPanel.add(new LibraryPanel(),   PANEL_LIBRARY);
        contentPanel.add(new SortPanel(),       PANEL_SORT);

        add(sidebar,      BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Show emergency panel first
        cardLayout.show(contentPanel, PANEL_EMERGENCY);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, SIDEBAR, 0, getHeight(), new Color(10, 15, 35));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        // Logo / App name
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBorder(emptyBorder(28, 20, 24, 20));
        logoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel logoIcon = new JLabel("⚡") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        logoIcon.setForeground(ACCENT);
        logoIcon.setAlignmentX(LEFT_ALIGNMENT);
        logoIcon.setBorder(emptyBorder(4, 6, 4, 6));

        JLabel appName = label("AlgoHub", new Font("Segoe UI", Font.BOLD, 18), TEXT);
        appName.setAlignmentX(LEFT_ALIGNMENT);
        JLabel appSub  = label("DSA Real-World App", FONT_SMALL, TEXT_MUTED);
        appSub.setAlignmentX(LEFT_ALIGNMENT);

        logoPanel.add(logoIcon);
        logoPanel.add(Box.createVerticalStrut(8));
        logoPanel.add(appName);
        logoPanel.add(appSub);
        sidebar.add(logoPanel);
        sidebar.add(makeSeparator());

        // Navigation section label
        JLabel navLabel = label("  MODULES", FONT_SMALL, TEXT_MUTED);
        navLabel.setAlignmentX(LEFT_ALIGNMENT);
        navLabel.setBorder(emptyBorder(14, 20, 8, 0));
        navLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sidebar.add(navLabel);

        // Nav buttons
        JButton btn1 = navButton("🏥", "Emergency Room",  "Min-Heap · Priority Queue", PANEL_EMERGENCY);
        JButton btn2 = navButton("🗺️", "City Navigator",  "Graph · Dijkstra's Algo",   PANEL_NAVIGATOR);
        JButton btn3 = navButton("📚", "Library System",  "Binary Search Tree (BST)",  PANEL_LIBRARY);
        JButton btn4 = navButton("📊", "Sort Visualizer", "Bubble·Select·Merge·Quick", PANEL_SORT);

        sidebar.add(btn1);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btn2);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btn3);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btn4);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeSeparator());

        // Footer
        JLabel footer = label("  Java Swing + Custom DSA", FONT_SMALL, TEXT_MUTED);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.setBorder(emptyBorder(12, 20, 16, 20));
        sidebar.add(footer);

        // Set first button active
        activeButton = btn1;
        setActive(btn1);

        return sidebar;
    }

    private JButton navButton(String icon, String title, String subtitle, String panelKey) {
        JButton btn = new JButton() {
            boolean hover = false;
            boolean active = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isActive = (this == activeButton);
                if (isActive) {
                    g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 30));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 10, 10);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(2, 2, 4, getHeight()-4, 4, 4);
                } else if (hover) {
                    g2.setColor(new Color(255, 255, 255, 12));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }

            @Override public boolean isOpaque() { return false; }
        };

        // Layout the button contents manually
        btn.setLayout(new BorderLayout(0, 0));
        btn.setBorder(emptyBorder(10, 20, 10, 20));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.X_AXIS));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLabel.setPreferredSize(new Dimension(30, 30));
        iconLabel.setForeground(ACCENT);

        JPanel textPane = new JPanel();
        textPane.setOpaque(false);
        textPane.setLayout(new BoxLayout(textPane, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT);
        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_SMALL);
        subLabel.setForeground(TEXT_MUTED);
        textPane.add(titleLabel);
        textPane.add(subLabel);

        inner.add(iconLabel);
        inner.add(Box.createHorizontalStrut(10));
        inner.add(textPane);

        btn.add(inner, BorderLayout.CENTER);

        btn.addActionListener(e -> {
            setActive(btn);
            cardLayout.show(contentPanel, panelKey);
        });

        return btn;
    }

    private void setActive(JButton btn) {
        activeButton = btn;
        repaint();
    }

    private Component makeSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }
}
