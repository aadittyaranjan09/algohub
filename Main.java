package com.algohub;

import com.algohub.gui.MainFrame;
import com.algohub.gui.UITheme;

import javax.swing.*;

/**
 * AlgoHub — DSA Real-World GUI Desktop App
 *
 * Entry point. Sets up look-and-feel and launches the main window.
 *
 * Modules:
 *  1. Emergency Room  → Min-Heap / Priority Queue
 *  2. City Navigator  → Graph + Dijkstra's Shortest Path
 *  3. Library System  → Binary Search Tree (BST)
 *  4. Sort Visualizer → Bubble, Selection, Merge, Quick Sort
 */
public class Main {

    public static void main(String[] args) {
        // Apply global dark theme defaults before any window is created
        UITheme.applyGlobalDefaults();

        SwingUtilities.invokeLater(() -> {
            try {
                // Use system rendering hints for crisp text
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
            } catch (Exception ignored) {}

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
