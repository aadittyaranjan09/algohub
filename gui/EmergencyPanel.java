package com.algohub.gui;

import com.algohub.dsa.MinHeap;
import com.algohub.model.Patient;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

import static com.algohub.gui.UITheme.*;

/**
 * Emergency Room Triage Panel — DSA: Min-Heap (Priority Queue)
 *
 * Real-world scenario: Patients arriving at an ER are triaged by urgency.
 * A CRITICAL patient always gets treated before a HIGH/MEDIUM/LOW patient,
 * regardless of arrival order — exactly what a Min-Heap provides.
 */
public class EmergencyPanel extends JPanel {

    private final MinHeap<Patient> heap    = new MinHeap<>();
    private final DefaultTableModel queueModel;
    private final DefaultTableModel servedModel;
    private final JLabel nextLabel;
    private final JLabel statsLabel;

    // Form fields
    private JTextField nameField, ageField, conditionField;
    private JComboBox<String> priorityBox;

    private static final Color[] PRIORITY_COLORS = {
        DANGER,                    // CRITICAL
        new Color(230, 90, 20),    // HIGH
        WARNING,                   // MEDIUM
        SUCCESS                    // LOW
    };

    public EmergencyPanel() {
        setBackground(BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(emptyBorder(20, 20, 20, 20));

        // ── Title ────────────────────────────────────────────────────────
        JPanel titleBar = panel(BG);
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.X_AXIS));
        JLabel icon  = label("🏥", FONT_TITLE, TEXT);
        JLabel title = label("  Emergency Room Triage  ", FONT_TITLE, TEXT);
        JLabel sub   = label("— Min-Heap Priority Queue", new Font("Segoe UI", Font.ITALIC, 14), TEXT_MUTED);
        titleBar.add(icon); titleBar.add(title); titleBar.add(sub);
        titleBar.add(Box.createHorizontalGlue());
        statsLabel = label("Queue: 0  |  Served: 0", FONT_BODY, ACCENT2);
        titleBar.add(statsLabel);

        // ── Table columns ─────────────────────────────────────────────────
        String[] cols = {"#ID", "Patient Name", "Age", "Priority", "Condition", "Arrived At"};
        queueModel  = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        servedModel = new DefaultTableModel(new String[]{"#ID","Name","Priority","Served At"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        // ── Left: Add Form ────────────────────────────────────────────────
        JPanel left = buildFormPanel();

        // ── Center: Queue Table ───────────────────────────────────────────
        JTable queueTable = styledTable(queueModel);
        customizeQueueRenderer(queueTable);
        JScrollPane queueScroll = darkScroll(queueTable);
        queueScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER), "  Live Queue (Min-Heap)  ",
            0, 0, FONT_H2, ACCENT));

        // ── Right: Next Patient + Served Log ─────────────────────────────
        JPanel right = panel(BG);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(280, 0));

        // "Next to be served" card
        JPanel nextCard = card(CARD);
        nextCard.setLayout(new BoxLayout(nextCard, BoxLayout.Y_AXIS));
        nextCard.setBorder(emptyBorder(14, 16, 14, 16));
        nextCard.setMaximumSize(new Dimension(280, 140));
        nextCard.add(label("Next Patient", FONT_H2, TEXT_MUTED));
        nextCard.add(Box.createVerticalStrut(6));
        nextLabel = label("  — Queue is empty —  ", FONT_BODY, TEXT_MUTED);
        nextLabel.setAlignmentX(LEFT_ALIGNMENT);
        nextCard.add(nextLabel);

        JButton serveBtn = button("  ▶  Serve Next Patient  ", ACCENT, Color.WHITE);
        serveBtn.setAlignmentX(LEFT_ALIGNMENT);
        serveBtn.addActionListener(e -> serveNext());
        nextCard.add(Box.createVerticalStrut(10));
        nextCard.add(serveBtn);

        // Served log
        JTable servedTable = styledTable(servedModel);
        JScrollPane servedScroll = darkScroll(servedTable);
        servedScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER), "  Served Patients  ",
            0, 0, FONT_H2, SUCCESS));

        right.add(nextCard);
        right.add(Box.createVerticalStrut(12));
        right.add(servedScroll);

        // ── DSA Explainer ─────────────────────────────────────────────────
        JPanel infoBar = panel(SURFACE);
        infoBar.setBorder(emptyBorder(8, 14, 8, 14));
        infoBar.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 0));
        infoBar.add(badge("CRITICAL", DANGER));
        infoBar.add(badge("HIGH", new Color(230,90,20)));
        infoBar.add(badge("MEDIUM", WARNING));
        infoBar.add(badge("LOW", SUCCESS));
        infoBar.add(Box.createHorizontalStrut(20));
        infoBar.add(label("insert O(log n) · extractMin O(log n) · peek O(1)", FONT_SMALL, TEXT_MUTED));

        // ── Assemble ──────────────────────────────────────────────────────
        add(titleBar, BorderLayout.NORTH);
        JPanel center = panel(BG);
        center.setLayout(new BorderLayout(10, 0));
        center.add(left, BorderLayout.WEST);
        center.add(queueScroll, BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
        add(infoBar, BorderLayout.SOUTH);

        // Pre-load with sample patients
        seedSamplePatients();
    }

    // ── Build add-patient form ────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel form = card(CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(emptyBorder(16, 16, 16, 16));
        form.setPreferredSize(new Dimension(230, 0));

        form.add(label("Add New Patient", FONT_H2, TEXT));
        form.add(Box.createVerticalStrut(14));

        nameField      = UITheme.textField("Full Name");
        ageField       = UITheme.textField("Age");
        conditionField = UITheme.textField("Condition / Complaint");
        priorityBox    = UITheme.comboBox("🔴 CRITICAL", "🟠 HIGH", "🟡 MEDIUM", "🟢 LOW");

        addField(form, "Patient Name", nameField);
        addField(form, "Age", ageField);
        addField(form, "Condition", conditionField);
        addField(form, "Priority Level", priorityBox);

        JButton addBtn = button("➕  Add to Queue", ACCENT, Color.WHITE);
        addBtn.setAlignmentX(LEFT_ALIGNMENT);
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addBtn.addActionListener(e -> addPatient());
        form.add(Box.createVerticalStrut(10));
        form.add(addBtn);

        JButton clearBtn = button("🗑  Clear Queue", DANGER, Color.WHITE);
        clearBtn.setAlignmentX(LEFT_ALIGNMENT);
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        clearBtn.addActionListener(e -> clearQueue());
        form.add(Box.createVerticalStrut(6));
        form.add(clearBtn);

        return form;
    }

    private void addField(JPanel parent, String labelText, JComponent field) {
        JLabel lbl = label(labelText, FONT_SMALL, TEXT_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    // ── Actions ───────────────────────────────────────────────────────────
    private void addPatient() {
        String name = nameField.getText().trim();
        String ageTxt = ageField.getText().trim();
        String condition = conditionField.getText().trim();
        int priority = priorityBox.getSelectedIndex() + 1;

        if (name.isEmpty() || ageTxt.isEmpty() || condition.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int age = Integer.parseInt(ageTxt);
            Patient p = new Patient(name, age, priority, condition);
            heap.insert(p);
            refreshQueueTable();
            nameField.setText(""); ageField.setText(""); conditionField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number.", "Input Error",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void serveNext() {
        if (heap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Queue is empty!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Patient p = heap.extractMin();
        String now = java.time.LocalTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        servedModel.insertRow(0, new Object[]{p.getId(), p.getName(), p.getPriorityLabel(), now});
        refreshQueueTable();
    }

    private void clearQueue() {
        while (!heap.isEmpty()) heap.extractMin();
        refreshQueueTable();
    }

    private void refreshQueueTable() {
        queueModel.setRowCount(0);
        List<Patient> snap = heap.snapshot();
        // Sort snapshot by priority for display clarity
        snap.sort(Comparator.comparingInt(Patient::getPriority));
        for (Patient p : snap) {
            queueModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(),
                p.getPriorityLabel(), p.getCondition(), p.getArrivalTime()
            });
        }
        // Update next-patient label
        Patient next = heap.peek();
        if (next != null) {
            nextLabel.setText("<html><b>" + next.getName() + "</b> · " + next.getPriorityLabel() + "<br>"
                    + next.getCondition() + "</html>");
            nextLabel.setForeground(PRIORITY_COLORS[next.getPriority() - 1]);
        } else {
            nextLabel.setText("  — Queue is empty —  ");
            nextLabel.setForeground(TEXT_MUTED);
        }
        statsLabel.setText("Queue: " + heap.size() + "  |  Served: " + servedModel.getRowCount());
    }

    // ── Styling helpers ───────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setFont(FONT_MONO);
        t.setRowHeight(28);
        t.setGridColor(BORDER);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setBackground(CARD);
        t.getTableHeader().setForeground(TEXT_MUTED);
        t.getTableHeader().setFont(FONT_SMALL);
        return t;
    }

    private void customizeQueueRenderer(JTable table) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? ACCENT : (row % 2 == 0 ? SURFACE : CARD));
                setForeground(TEXT);
                if (col == 3 && v != null) {
                    switch (v.toString()) {
                        case "CRITICAL" -> setForeground(DANGER);
                        case "HIGH"     -> setForeground(new Color(230, 90, 20));
                        case "MEDIUM"   -> setForeground(WARNING);
                        case "LOW"      -> setForeground(SUCCESS);
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
    }

    private JScrollPane darkScroll(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBackground(SURFACE);
        sp.getViewport().setBackground(SURFACE);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JLabel badge(String text, Color color) {
        JLabel l = new JLabel("  " + text + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(color);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        l.setFont(FONT_SMALL);
        l.setForeground(color);
        return l;
    }

    private void seedSamplePatients() {
        heap.insert(new Patient("Raj Kumar",      45, 2, "Chest pain"));
        heap.insert(new Patient("Priya Sharma",   28, 1, "Cardiac arrest"));
        heap.insert(new Patient("Amit Verma",     62, 3, "Broken arm"));
        heap.insert(new Patient("Sunita Patel",   35, 4, "Mild fever"));
        heap.insert(new Patient("Arjun Singh",    19, 2, "Head trauma"));
        heap.insert(new Patient("Kavya Nair",     55, 1, "Stroke symptoms"));
        refreshQueueTable();
    }
}
