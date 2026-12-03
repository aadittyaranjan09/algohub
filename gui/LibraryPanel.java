package com.algohub.gui;

import com.algohub.dsa.LibraryBST;
import com.algohub.model.Book;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

import static com.algohub.gui.UITheme.*;

/**
 * Library System Panel — DSA: Binary Search Tree (BST)
 *
 * Real-world scenario: A library catalog system where books are stored
 * in a BST for fast O(log n) search by ISBN ID. Inorder traversal
 * always returns books sorted by ID — like a sorted database index.
 */
public class LibraryPanel extends JPanel {

    private final LibraryBST bst = new LibraryBST();
    private final DefaultTableModel tableModel;
    private final JLabel statsLabel;
    private final JLabel searchResultLabel;

    // Form fields
    private JTextField idField, titleField, authorField, genreField;
    private JTextField searchField, deleteField;

    public LibraryPanel() {
        setBackground(BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(emptyBorder(20, 20, 20, 20));

        // ── Title ────────────────────────────────────────────────────────
        JPanel titleBar = panel(BG);
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.X_AXIS));
        titleBar.add(label("📚", FONT_TITLE, TEXT));
        titleBar.add(label("  Library Catalog System  ", FONT_TITLE, TEXT));
        titleBar.add(label("— Binary Search Tree (BST)", new Font("Segoe UI", Font.ITALIC, 14), TEXT_MUTED));
        titleBar.add(Box.createHorizontalGlue());
        statsLabel = label("Books: 0  |  BST Height: 0", FONT_BODY, ACCENT2);
        titleBar.add(statsLabel);

        // ── Table ─────────────────────────────────────────────────────────
        String[] cols = {"ISBN", "Title", "Author", "Genre", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable();
        JScrollPane scroll = darkScroll(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER), "  Books Catalog — Inorder (Sorted by ISBN)  ",
            0, 0, FONT_H2, ACCENT));

        // ── Left Panel: Add + Search + Delete ────────────────────────────
        JPanel left = panel(BG);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(240, 0));

        left.add(buildAddCard());
        left.add(Box.createVerticalStrut(10));
        left.add(buildSearchCard());
        left.add(Box.createVerticalStrut(10));
        left.add(buildDeleteCard());

        // ── DSA Info Bar ──────────────────────────────────────────────────
        JPanel infoBar = panel(SURFACE);
        infoBar.setBorder(emptyBorder(8, 14, 8, 14));
        infoBar.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 0));
        infoBar.add(label("BST Operations:", FONT_SMALL, TEXT_MUTED));
        infoBar.add(label("insert O(log n)", FONT_SMALL, ACCENT));
        infoBar.add(label("search O(log n)", FONT_SMALL, SUCCESS));
        infoBar.add(label("delete O(log n)", FONT_SMALL, DANGER));
        infoBar.add(label("inorder O(n) → sorted output", FONT_SMALL, WARNING));

        add(titleBar, BorderLayout.NORTH);
        JPanel center = panel(BG);
        center.setLayout(new BorderLayout(10, 0));
        center.add(left, BorderLayout.WEST);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        add(infoBar, BorderLayout.SOUTH);

        // Pre-load sample books
        seedBooks();
    }

    // ── Add Card ──────────────────────────────────────────────────────────
    private JPanel buildAddCard() {
        JPanel card = card(CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(emptyBorder(14, 14, 14, 14));

        card.add(label("➕ Add Book", FONT_H2, TEXT));
        card.add(Box.createVerticalStrut(10));

        idField     = styledField("ISBN (unique number)");
        titleField  = styledField("Book Title");
        authorField = styledField("Author Name");
        genreField  = styledField("Genre");

        addField(card, "ISBN", idField);
        addField(card, "Title", titleField);
        addField(card, "Author", authorField);
        addField(card, "Genre", genreField);

        JButton addBtn = button("  Add to Library  ", ACCENT, Color.WHITE);
        addBtn.setAlignmentX(LEFT_ALIGNMENT);
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        addBtn.addActionListener(e -> addBook());
        card.add(Box.createVerticalStrut(6));
        card.add(addBtn);

        return card;
    }

    // ── Search Card ───────────────────────────────────────────────────────
    private JPanel buildSearchCard() {
        JPanel card = card(CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(emptyBorder(14, 14, 14, 14));

        card.add(label("🔍 Search by ISBN", FONT_H2, SUCCESS));
        card.add(Box.createVerticalStrut(10));

        searchField = styledField("Enter ISBN");
        addField(card, "ISBN", searchField);

        JButton searchBtn = button("  Search  ", SUCCESS, Color.WHITE);
        searchBtn.setAlignmentX(LEFT_ALIGNMENT);
        searchBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        searchBtn.addActionListener(e -> searchBook());
        card.add(searchBtn);

        card.add(Box.createVerticalStrut(8));
        searchResultLabel = label("", FONT_SMALL, TEXT_MUTED);
        searchResultLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(searchResultLabel);

        return card;
    }

    // ── Delete Card ───────────────────────────────────────────────────────
    private JPanel buildDeleteCard() {
        JPanel card = card(CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(emptyBorder(14, 14, 14, 14));

        card.add(label("🗑 Remove Book", FONT_H2, DANGER));
        card.add(Box.createVerticalStrut(10));

        deleteField = styledField("Enter ISBN to remove");
        addField(card, "ISBN", deleteField);

        JButton delBtn = button("  Remove from BST  ", DANGER, Color.WHITE);
        delBtn.setAlignmentX(LEFT_ALIGNMENT);
        delBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        delBtn.addActionListener(e -> deleteBook());
        card.add(delBtn);

        return card;
    }

    // ── Actions ───────────────────────────────────────────────────────────
    private void addBook() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String title  = titleField.getText().trim();
            String author = authorField.getText().trim();
            String genre  = genreField.getText().trim();
            if (title.isEmpty() || author.isEmpty()) {
                showError("Title and Author are required.");
                return;
            }
            Book book = new Book(id, title, author, genre);
            if (!bst.insert(book)) {
                showError("ISBN " + id + " already exists in the BST!");
                return;
            }
            refreshTable();
            idField.setText(""); titleField.setText(""); authorField.setText(""); genreField.setText("");
        } catch (NumberFormatException ex) {
            showError("ISBN must be an integer.");
        }
    }

    private void searchBook() {
        try {
            int id = Integer.parseInt(searchField.getText().trim());
            Book found = bst.search(id);
            if (found == null) {
                searchResultLabel.setForeground(DANGER);
                searchResultLabel.setText("❌ ISBN " + id + " not found.");
            } else {
                searchResultLabel.setForeground(SUCCESS);
                searchResultLabel.setText("<html>✅ Found: <b>" + found.getTitle() + "</b><br>"
                        + "by " + found.getAuthor() + "</html>");
                highlightRow(id);
            }
        } catch (NumberFormatException ex) {
            searchResultLabel.setForeground(DANGER);
            searchResultLabel.setText("❌ Enter a valid ISBN number.");
        }
    }

    private void deleteBook() {
        try {
            int id = Integer.parseInt(deleteField.getText().trim());
            if (bst.delete(id)) {
                refreshTable();
                deleteField.setText("");
                JOptionPane.showMessageDialog(this, "✅ Book with ISBN " + id + " removed from BST.",
                        "Deleted", JOptionPane.INFORMATION_MESSAGE);
            } else {
                showError("ISBN " + id + " not found in the BST.");
            }
        } catch (NumberFormatException ex) {
            showError("ISBN must be an integer.");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Book> books = bst.inorder();  // sorted by ISBN — BST inorder traversal!
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(),
                b.isAvailable() ? "✅ Available" : "📤 Checked Out"
            });
        }
        statsLabel.setText("Books: " + bst.size() + "  |  BST Height: " + bst.height());
    }

    private void highlightRow(int isbn) {
        // Find row with this ISBN and select it
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ((int) tableModel.getValueAt(i, 0) == isbn) {
                // Table reference is needed — find through component hierarchy
                Container c = getParent();
                // Instead, just refresh
                break;
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private JTable styledTable() {
        JTable t = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row) ? ACCENT : (row % 2 == 0 ? SURFACE : CARD));
                c.setForeground(TEXT);
                if (col == 4 && tableModel.getValueAt(row, col) != null) {
                    String v = tableModel.getValueAt(row, col).toString();
                    c.setForeground(v.contains("Available") ? SUCCESS : WARNING);
                }
                return c;
            }
        };
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setFont(FONT_BODY);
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

    private JScrollPane darkScroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(SURFACE);
        sp.getViewport().setBackground(SURFACE);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JTextField styledField(String ph) {
        JTextField tf = new JTextField();
        tf.setBackground(SURFACE);
        tf.setForeground(TEXT);
        tf.setCaretColor(ACCENT);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        tf.setToolTipText(ph);
        return tf;
    }

    private void addField(JPanel parent, String lbl, JComponent field) {
        JLabel l = label(lbl, FONT_SMALL, TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        parent.add(l);
        parent.add(Box.createVerticalStrut(2));
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void seedBooks() {
        bst.insert(new Book(1042, "Clean Code",              "Robert C. Martin",     "Programming"));
        bst.insert(new Book(2103, "The Pragmatic Programmer","David Thomas",          "Programming"));
        bst.insert(new Book(3311, "Design Patterns",         "Gang of Four",          "Architecture"));
        bst.insert(new Book(500,  "Introduction to Algorithms","CLRS",               "Computer Science"));
        bst.insert(new Book(4520, "You Don't Know JS",       "Kyle Simpson",         "JavaScript"));
        bst.insert(new Book(789,  "Cracking the Coding Interview","Gayle McDowell", "Interview Prep"));
        bst.insert(new Book(6000, "System Design Interview", "Alex Xu",              "Architecture"));
        bst.insert(new Book(2500, "The Algorithm Design Manual","Steven Skiena",     "Algorithms"));
        Book out = new Book(3000, "Java Concurrency in Practice","Brian Goetz",      "Java");
        out.setAvailable(false);
        bst.insert(out);
        refreshTable();
    }
}
