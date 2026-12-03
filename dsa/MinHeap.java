package com.algohub.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic Min-Heap (Priority Queue) implementation.
 * Used in the Emergency Room panel for patient triage:
 *   - Lower priority number = higher urgency (1=CRITICAL gets served first)
 *   - insert()      → O(log n)
 *   - extractMin()  → O(log n)
 *   - peek()        → O(1)
 *
 * DSA Concept: Binary Heap stored as an array. Parent at index i,
 * children at 2i+1 and 2i+2. Maintains heap property after every operation.
 */
public class MinHeap<T extends Comparable<T>> {

    private final List<T> heap = new ArrayList<>();

    // ── Public API ───────────────────────────────────────────────────────

    /** Insert a new element and restore heap property upward. */
    public void insert(T item) {
        heap.add(item);
        heapifyUp(heap.size() - 1);
    }

    /** Remove and return the minimum element; restore heap property downward. */
    public T extractMin() {
        if (heap.isEmpty()) return null;
        T min  = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }
        return min;
    }

    /** View the minimum without removing. */
    public T peek() { return heap.isEmpty() ? null : heap.get(0); }

    public boolean isEmpty() { return heap.isEmpty(); }
    public int     size()    { return heap.size(); }

    /** Returns a snapshot of the internal array (for visualization). */
    public List<T> snapshot() { return new ArrayList<>(heap); }

    // ── Internal Helpers ─────────────────────────────────────────────────

    /** Bubble up: swap with parent while smaller than parent. */
    private void heapifyUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).compareTo(heap.get(parent)) < 0) {
                swap(i, parent);
                i = parent;
            } else break;
        }
    }

    /** Bubble down: swap with the smaller child while larger than a child. */
    private void heapifyDown(int i) {
        int size = heap.size();
        while (true) {
            int smallest = i;
            int left  = 2 * i + 1;
            int right = 2 * i + 2;
            if (left  < size && heap.get(left ).compareTo(heap.get(smallest)) < 0) smallest = left;
            if (right < size && heap.get(right).compareTo(heap.get(smallest)) < 0) smallest = right;
            if (smallest != i) { swap(i, smallest); i = smallest; }
            else break;
        }
    }

    private void swap(int a, int b) {
        T tmp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, tmp);
    }
}
