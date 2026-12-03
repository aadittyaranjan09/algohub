package com.algohub.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralized UI theme: colors, fonts, and factory methods for styled components.
 */
public final class UITheme {

    // ── Color Palette ─────────────────────────────────────────────────────
    public static final Color BG          = new Color(12, 14, 28);
    public static final Color SURFACE     = new Color(20, 25, 48);
    public static final Color CARD        = new Color(28, 35, 65);
    public static final Color BORDER      = new Color(45, 55, 90);
    public static final Color ACCENT      = new Color(108, 99, 255);
    public static final Color ACCENT2     = new Color(6, 182, 212);
    public static final Color SUCCESS     = new Color(16, 185, 129);
    public static final Color DANGER      = new Color(239, 68, 68);
    public static final Color WARNING     = new Color(245, 158, 11);
    public static final Color INFO        = new Color(59, 130, 246);
    public static final Color TEXT        = new Color(225, 230, 252);
    public static final Color TEXT_MUTED  = new Color(120, 130, 170);
    public static final Color SIDEBAR     = new Color(14, 18, 38);

    // ── Fonts ─────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_H2     = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO   = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD,  13);

    private UITheme() {}

    // ── Factory Methods ───────────────────────────────────────────────────

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setOpaque(false);
        return l;
    }

    public static JButton button(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return btn;
    }

    public static JTextField textField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setBackground(CARD);
        tf.setForeground(TEXT);
        tf.setCaretColor(ACCENT);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    public static JComboBox<String> comboBox(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(CARD);
        cb.setForeground(TEXT);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        return cb;
    }

    /** A JPanel with a flat dark background and optional rounded border. */
    public static JPanel panel(Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        p.setOpaque(true);
        return p;
    }

    /** Rounded card panel. */
    public static JPanel card(Color bg) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
    }

    /** Thin separator line. */
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BORDER);
        return sep;
    }

    public static Border emptyBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** Apply dark styling globally to UIManager. */
    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background",          BG);
        UIManager.put("OptionPane.background",     SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Button.background",         CARD);
        UIManager.put("Button.foreground",         TEXT);
        UIManager.put("Label.foreground",          TEXT);
        UIManager.put("ComboBox.background",       CARD);
        UIManager.put("ComboBox.foreground",       TEXT);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background",           SURFACE);
        UIManager.put("List.foreground",           TEXT);
        UIManager.put("List.selectionBackground",  ACCENT);
        UIManager.put("ScrollBar.thumb",           CARD);
        UIManager.put("ScrollBar.track",           SURFACE);
        UIManager.put("ScrollPane.background",     SURFACE);
        UIManager.put("TextField.background",      CARD);
        UIManager.put("TextField.foreground",      TEXT);
        UIManager.put("TextField.caretForeground", ACCENT);
        UIManager.put("TextArea.background",       CARD);
        UIManager.put("TextArea.foreground",       TEXT);
    }
}
