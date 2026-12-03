package com.algohub.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

import static com.algohub.gui.UITheme.*;

/**
 * Sorting Visualizer Panel — DSA: Bubble Sort, Selection Sort, Merge Sort, Quick Sort
 *
 * Real-world: Sorting is fundamental to database engines, search results ranking,
 * file systems, and countless other applications. This panel animates each
 * algorithm step-by-step using a Swing Timer.
 *
 * Visual color coding:
 *   🟣 Purple  — unsorted element
 *   🟡 Yellow  — elements being compared
 *   🔴 Red     — elements being swapped
 *   🟢 Green   — element in sorted position
 */
public class SortPanel extends JPanel {

    // ── State ─────────────────────────────────────────────────────────────
    private int[]     arr;
    private int[]     colors;  // 0=default, 1=comparing, 2=swapping, 3=sorted
    private int       arraySize   = 30;
    private int       comparisons = 0;
    private int       swaps       = 0;
    private long      startTime   = 0;
    private boolean   sorting     = false;
    private Thread    sortThread;
    private int       delayMs     = 60;

    // ── UI ────────────────────────────────────────────────────────────────
    private final BarsCanvas canvas;
    private JLabel statsLabel;
    private JLabel statusLabel;
    private JComboBox<String> algoBox;
    private JSlider sizeSlider, speedSlider;

    private static final int C_DEFAULT   = 0;
    private static final int C_COMPARING = 1;
    private static final int C_SWAPPING  = 2;
    private static final int C_SORTED    = 3;

    public SortPanel() {
        setBackground(BG);
        setLayout(new BorderLayout(10, 10));
        setBorder(emptyBorder(20, 20, 20, 20));

        // ── Title ────────────────────────────────────────────────────────
        JPanel titleBar = panel(BG);
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.X_AXIS));
        titleBar.add(label("📊", FONT_TITLE, TEXT));
        titleBar.add(label("  Sorting Visualizer  ", FONT_TITLE, TEXT));
        titleBar.add(label("— Bubble · Selection · Merge · Quick Sort", new Font("Segoe UI", Font.ITALIC, 13), TEXT_MUTED));

        // ── Controls ──────────────────────────────────────────────────────
        JPanel controls = panel(SURFACE);
        controls.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 8));
        controls.setBorder(emptyBorder(4, 10, 4, 10));

        algoBox = UITheme.comboBox(
            "🫧 Bubble Sort", "📍 Selection Sort", "🔀 Merge Sort", "⚡ Quick Sort"
        );
        algoBox.setPreferredSize(new Dimension(165, 30));

        sizeSlider  = makeSlider(5, 60, 30);
        speedSlider = makeSlider(1, 10, 5);

        JButton genBtn  = button("🎲 Generate", CARD,    TEXT);
        JButton sortBtn = button("▶ Sort",      ACCENT,  Color.WHITE);
        JButton stopBtn = button("■ Stop",      DANGER,  Color.WHITE);

        genBtn .addActionListener(e -> { stopSort(); generateArray(); });
        sortBtn.addActionListener(e -> startSort());
        stopBtn.addActionListener(e -> stopSort());

        sizeSlider.addChangeListener(e -> {
            if (!sorting) { arraySize = sizeSlider.getValue(); generateArray(); }
        });
        speedSlider.addChangeListener(e -> delayMs = 210 - speedSlider.getValue() * 20);

        controls.add(label("Algorithm:", FONT_BODY, TEXT_MUTED)); controls.add(algoBox);
        controls.add(label("  Size:", FONT_BODY, TEXT_MUTED));    controls.add(sizeSlider);
        controls.add(label("  Speed:", FONT_BODY, TEXT_MUTED));   controls.add(speedSlider);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(genBtn); controls.add(sortBtn); controls.add(stopBtn);

        // ── Canvas ────────────────────────────────────────────────────────
        canvas = new BarsCanvas();
        canvas.setBorder(BorderFactory.createLineBorder(BORDER));

        // ── Stats Bar ─────────────────────────────────────────────────────
        JPanel statsBar = panel(CARD);
        statsBar.setLayout(new BorderLayout());
        statsBar.setBorder(emptyBorder(8, 16, 8, 16));
        statsLabel  = label("Comparisons: 0   |   Swaps: 0   |   Time: 0 ms", FONT_BODY, TEXT_MUTED);
        statusLabel = label("  Ready — click Generate then Sort", FONT_BODY, ACCENT2);
        statsBar.add(statsLabel,  BorderLayout.WEST);
        statsBar.add(statusLabel, BorderLayout.EAST);

        // ── Color Legend ──────────────────────────────────────────────────
        JPanel legend = panel(SURFACE);
        legend.setLayout(new FlowLayout(FlowLayout.RIGHT, 16, 4));
        legend.add(legendDot(ACCENT,   "Unsorted"));
        legend.add(legendDot(WARNING,  "Comparing"));
        legend.add(legendDot(DANGER,   "Swapping"));
        legend.add(legendDot(SUCCESS,  "Sorted"));

        JPanel south = panel(BG);
        south.setLayout(new BorderLayout());
        south.add(statsBar, BorderLayout.NORTH);
        south.add(legend,   BorderLayout.SOUTH);

        JPanel top = panel(BG);
        top.setLayout(new BorderLayout());
        top.add(titleBar, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);

        add(top,    BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(south,  BorderLayout.SOUTH);

        generateArray();
    }

    // ── Array Generation ──────────────────────────────────────────────────
    private void generateArray() {
        comparisons = swaps = 0;
        arr    = new int[arraySize];
        colors = new int[arraySize];
        Random rng = new Random();
        for (int i = 0; i < arraySize; i++) arr[i] = 10 + rng.nextInt(91);
        updateStats(false);
        canvas.repaint();
        statusLabel.setText("  Ready");
        statusLabel.setForeground(ACCENT2);
    }

    // ── Sort Dispatch ──────────────────────────────────────────────────────
    private void startSort() {
        if (sorting) return;
        sorting   = true;
        startTime = System.currentTimeMillis();
        comparisons = swaps = 0;
        colors = new int[arr.length];

        String algo = (String) algoBox.getSelectedItem();
        statusLabel.setForeground(WARNING);
        statusLabel.setText("  Sorting with " + (algo != null ? algo : "..."));

        sortThread = new Thread(() -> {
            try {
                if (algo != null && algo.contains("Bubble"))    bubbleSort();
                else if (algo != null && algo.contains("Select")) selectionSort();
                else if (algo != null && algo.contains("Merge")) mergeSort(0, arr.length - 1);
                else                                              quickSort(0, arr.length - 1);

                // Mark all sorted
                Arrays.fill(colors, C_SORTED);
                repaintCanvas();
                SwingUtilities.invokeLater(() -> {
                    long elapsed = System.currentTimeMillis() - startTime;
                    updateStats(true);
                    statusLabel.setForeground(SUCCESS);
                    statusLabel.setText("  ✅ Done! Time: " + elapsed + " ms");
                });
            } catch (InterruptedException ignored) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setForeground(DANGER);
                    statusLabel.setText("  ■ Stopped");
                });
            } finally {
                sorting = false;
            }
        });
        sortThread.setDaemon(true);
        sortThread.start();
    }

    private void stopSort() {
        if (sortThread != null && sortThread.isAlive()) sortThread.interrupt();
        sorting = false;
        colors = new int[arr.length];
        canvas.repaint();
    }

    // ── Sorting Algorithms ────────────────────────────────────────────────

    private void bubbleSort() throws InterruptedException {
        int n = arr.length;
        for (int i = 0; i < n - 1 && !Thread.interrupted(); i++) {
            for (int j = 0; j < n - i - 1 && !Thread.interrupted(); j++) {
                comparisons++;
                colors[j] = C_COMPARING; colors[j+1] = C_COMPARING;
                repaintAndSleep();
                if (arr[j] > arr[j+1]) {
                    swaps++;
                    colors[j] = C_SWAPPING; colors[j+1] = C_SWAPPING;
                    repaintAndSleep();
                    int tmp = arr[j]; arr[j] = arr[j+1]; arr[j+1] = tmp;
                }
                colors[j] = C_DEFAULT; colors[j+1] = C_DEFAULT;
            }
            colors[n - i - 1] = C_SORTED;
        }
        if (arr.length > 0) colors[0] = C_SORTED;
    }

    private void selectionSort() throws InterruptedException {
        int n = arr.length;
        for (int i = 0; i < n - 1 && !Thread.interrupted(); i++) {
            int minIdx = i;
            colors[minIdx] = C_COMPARING;
            for (int j = i + 1; j < n && !Thread.interrupted(); j++) {
                comparisons++;
                colors[j] = C_COMPARING;
                repaintAndSleep();
                if (arr[j] < arr[minIdx]) {
                    colors[minIdx] = C_DEFAULT;
                    minIdx = j;
                    colors[minIdx] = C_SWAPPING;
                } else {
                    colors[j] = C_DEFAULT;
                }
            }
            if (minIdx != i) {
                swaps++;
                colors[i] = C_SWAPPING;
                repaintAndSleep();
                int tmp = arr[i]; arr[i] = arr[minIdx]; arr[minIdx] = tmp;
            }
            colors[i]      = C_SORTED;
            colors[minIdx] = C_DEFAULT;
        }
        colors[arr.length - 1] = C_SORTED;
    }

    private void mergeSort(int l, int r) throws InterruptedException {
        if (l >= r || Thread.interrupted()) return;
        int m = (l + r) / 2;
        mergeSort(l, m);
        mergeSort(m + 1, r);
        merge(l, m, r);
    }

    private void merge(int l, int m, int r) throws InterruptedException {
        int[] left  = Arrays.copyOfRange(arr, l, m + 1);
        int[] right = Arrays.copyOfRange(arr, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < left.length && j < right.length && !Thread.interrupted()) {
            comparisons++;
            colors[k] = C_COMPARING;
            repaintAndSleep();
            if (left[i] <= right[j]) { arr[k++] = left[i++]; }
            else                     { arr[k++] = right[j++]; swaps++; }
            colors[k-1] = C_SORTED;
        }
        while (i < left.length)  { arr[k] = left[i++];  colors[k] = C_SORTED; k++; }
        while (j < right.length) { arr[k] = right[j++]; colors[k] = C_SORTED; k++; }
        repaintCanvas();
    }

    private void quickSort(int low, int high) throws InterruptedException {
        if (low < high && !Thread.interrupted()) {
            int p = partition(low, high);
            quickSort(low, p - 1);
            quickSort(p + 1, high);
        }
        if (low >= 0 && low < colors.length) colors[low] = C_SORTED;
    }

    private int partition(int low, int high) throws InterruptedException {
        int pivot = arr[high];
        colors[high] = C_SWAPPING;
        int i = low - 1;
        for (int j = low; j < high && !Thread.interrupted(); j++) {
            comparisons++;
            colors[j] = C_COMPARING;
            repaintAndSleep();
            if (arr[j] < pivot) {
                i++;
                swaps++;
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
                colors[i] = C_SWAPPING;
            }
            colors[j] = C_DEFAULT;
        }
        int tmp = arr[i+1]; arr[i+1] = arr[high]; arr[high] = tmp;
        colors[high] = C_DEFAULT;
        colors[i+1]  = C_SORTED;
        repaintCanvas();
        return i + 1;
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private void repaintAndSleep() throws InterruptedException {
        repaintCanvas();
        Thread.sleep(delayMs);
    }

    private void repaintCanvas() {
        SwingUtilities.invokeLater(() -> { canvas.repaint(); updateStats(false); });
    }

    private void updateStats(boolean done) {
        long elapsed = done ? System.currentTimeMillis() - startTime : 0;
        String time  = done ? elapsed + " ms" : "—";
        statsLabel.setText("Comparisons: " + comparisons + "   |   Swaps: " + swaps + "   |   Time: " + time);
    }

    private JSlider makeSlider(int min, int max, int val) {
        JSlider s = new JSlider(min, max, val);
        s.setBackground(SURFACE);
        s.setForeground(TEXT);
        s.setPreferredSize(new Dimension(100, 28));
        return s;
    }

    private JLabel legendDot(Color c, String text) {
        JLabel l = new JLabel("●  " + text);
        l.setFont(FONT_SMALL);
        l.setForeground(c);
        return l;
    }

    // ── Bars Canvas ────────────────────────────────────────────────────────
    private class BarsCanvas extends JPanel {
        BarsCanvas() { setBackground(SURFACE); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (arr == null || arr.length == 0) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w     = getWidth();
            int h     = getHeight();
            int n     = arr.length;
            int pad   = 6;
            double bw = (double)(w - pad * 2) / n;
            int maxVal = 100;

            for (int i = 0; i < n; i++) {
                int barH = (int)((double) arr[i] / maxVal * (h - 40));
                int x    = (int)(pad + i * bw);
                int y    = h - barH - 20;
                int bwi  = Math.max(1, (int) bw - 2);

                // Bar color based on state
                Color barColor = switch (colors[i]) {
                    case C_COMPARING -> WARNING;
                    case C_SWAPPING  -> DANGER;
                    case C_SORTED    -> SUCCESS;
                    default          -> ACCENT;
                };

                // Gradient bar
                GradientPaint gp = new GradientPaint(
                    x, y, barColor.brighter(),
                    x, y + barH, new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 150)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, bwi, barH, 4, 4);

                // Value label for small arrays
                if (n <= 20) {
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.setColor(TEXT);
                    String val = String.valueOf(arr[i]);
                    g2.drawString(val, x + (bwi - g2.getFontMetrics().stringWidth(val))/2, y - 2);
                }
            }

            // Index markers
            if (n <= 25) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                g2.setColor(TEXT_MUTED);
                for (int i = 0; i < n; i++) {
                    int x = (int)(pad + i * bw + bw/2);
                    g2.drawString("" + i, x - 3, h - 4);
                }
            }
        }
    }
}
