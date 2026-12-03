package com.algohub.dsa;

import com.algohub.model.Book;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree (BST) for the Library System.
 * Books are stored and searched by their integer ID (ISBN).
 *
 * DSA Concepts:
 *   - insert()      → O(log n) average, O(n) worst
 *   - search()      → O(log n) average
 *   - delete()      → O(log n) average
 *   - inorder()     → O(n), produces sorted output
 *
 * Real-world: Database indexing, dictionary/spell check, file systems.
 */
public class LibraryBST {

    private Node root;
    private int  size;

    private static class Node {
        Book book;
        Node left, right;
        Node(Book b) { book = b; }
    }

    // ── Insert ────────────────────────────────────────────────────────────

    public boolean insert(Book book) {
        if (search(book.getId()) != null) return false;  // duplicate
        root = insert(root, book);
        size++;
        return true;
    }

    private Node insert(Node node, Book book) {
        if (node == null) return new Node(book);
        if (book.getId() < node.book.getId())       node.left  = insert(node.left,  book);
        else if (book.getId() > node.book.getId())  node.right = insert(node.right, book);
        return node;
    }

    // ── Search ────────────────────────────────────────────────────────────

    public Book search(int id) {
        Node n = search(root, id);
        return n == null ? null : n.book;
    }

    private Node search(Node node, int id) {
        if (node == null || node.book.getId() == id) return node;
        return id < node.book.getId()
                ? search(node.left,  id)
                : search(node.right, id);
    }

    // ── Delete ────────────────────────────────────────────────────────────

    public boolean delete(int id) {
        if (search(id) == null) return false;
        root = delete(root, id);
        size--;
        return true;
    }

    private Node delete(Node node, int id) {
        if (node == null) return null;
        if      (id < node.book.getId()) node.left  = delete(node.left,  id);
        else if (id > node.book.getId()) node.right = delete(node.right, id);
        else {
            // Node found — three cases
            if (node.left  == null) return node.right;
            if (node.right == null) return node.left;
            // Two children: replace with inorder successor (min of right subtree)
            Node successor = findMin(node.right);
            node.book      = successor.book;
            node.right     = delete(node.right, successor.book.getId());
        }
        return node;
    }

    private Node findMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // ── Traversals ────────────────────────────────────────────────────────

    /** Inorder traversal → returns books sorted by ID. */
    public List<Book> inorder() {
        List<Book> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    private void inorder(Node node, List<Book> list) {
        if (node == null) return;
        inorder(node.left, list);
        list.add(node.book);
        inorder(node.right, list);
    }

    /** Returns the BST height for visualization. */
    public int height() { return height(root); }
    private int height(Node n) {
        if (n == null) return 0;
        return 1 + Math.max(height(n.left), height(n.right));
    }

    public boolean isEmpty() { return root == null; }
    public int     size()    { return size; }
    public Node    getRoot() { return root; }

    // ── Nested Node class for tree drawing ────────────────────────────────
    public static class Node_ {
        public Book book;
        public Node_ left, right;
    }
}
