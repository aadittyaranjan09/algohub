package com.algohub.dsa;

import java.util.*;

/**
 * Weighted Undirected Graph using Adjacency Matrix.
 * Used in the City Navigator panel for finding shortest routes.
 *
 * DSA Concepts:
 *   - Graph representation (Adjacency Matrix)
 *   - Dijkstra's Algorithm → O((V + E) log V) via PriorityQueue
 *   - BFS → O(V + E) for connectivity check
 *
 * Real-world: GPS routing, network routing, maps
 */
public class CityGraph {

    private final int       numCities;
    private final String[]  cityNames;
    private final int[][]   adjMatrix;   // 0 = no road, >0 = distance in km

    // ── Pre-defined city positions for canvas drawing (x, y in pixels) ──
    public static final int[][] POSITIONS = {
        {110, 190},  // 0 Airport
        {240,  90},  // 1 Hospital
        {390,  70},  // 2 School
        {540, 140},  // 3 Mall
        {310, 270},  // 4 Park
        {150, 360},  // 5 Station
        {470, 320},  // 6 University
        {630,  80},  // 7 Police HQ
        {580, 270},  // 8 Market
        {340, 430},  // 9 Home
    };

    public static final String[] DEFAULT_CITIES = {
        "Airport", "Hospital", "School", "Mall", "Park",
        "Station", "University", "Police HQ", "Market", "Home"
    };

    public static final int[][] DEFAULT_EDGES = {
        // {from, to, weight_km}
        {0, 1,  5},   // Airport  ↔ Hospital
        {0, 5,  8},   // Airport  ↔ Station
        {1, 2,  6},   // Hospital ↔ School
        {1, 4, 10},   // Hospital ↔ Park
        {2, 3,  7},   // School   ↔ Mall
        {2, 7, 12},   // School   ↔ Police HQ
        {3, 7,  5},   // Mall     ↔ Police HQ
        {3, 4,  8},   // Mall     ↔ Park
        {3, 8,  6},   // Mall     ↔ Market
        {4, 5,  9},   // Park     ↔ Station
        {4, 6,  7},   // Park     ↔ University
        {5, 9, 11},   // Station  ↔ Home
        {6, 8,  5},   // University ↔ Market
        {6, 9,  8},   // University ↔ Home
        {7, 8,  9},   // Police HQ ↔ Market
        {8, 9, 13},   // Market  ↔ Home
    };

    public CityGraph(String[] cities, int[][] edges) {
        this.numCities = cities.length;
        this.cityNames = cities.clone();
        this.adjMatrix = new int[numCities][numCities];
        for (int[] e : edges) addEdge(e[0], e[1], e[2]);
    }

    public void addEdge(int u, int v, int weight) {
        adjMatrix[u][v] = weight;
        adjMatrix[v][u] = weight;
    }

    // ── Dijkstra's Algorithm ─────────────────────────────────────────────

    /**
     * Returns [distances[], prev[]] from the source node.
     * Use getPath(prev, dest) to reconstruct the shortest path.
     */
    public int[][] dijkstra(int src) {
        int[] dist = new int[numCities];
        int[] prev = new int[numCities];
        boolean[] visited = new boolean[numCities];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[src] = 0;

        // Min-heap: {nodeIndex, distance}
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{src, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0];
            if (visited[u]) continue;
            visited[u] = true;

            for (int v = 0; v < numCities; v++) {
                if (adjMatrix[u][v] > 0 && !visited[v]) {
                    int newDist = dist[u] + adjMatrix[u][v];
                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        prev[v] = u;
                        pq.offer(new int[]{v, newDist});
                    }
                }
            }
        }
        return new int[][]{dist, prev};
    }

    /** Reconstructs the path from prev[] array. */
    public List<Integer> getPath(int[] prev, int dest) {
        List<Integer> path = new ArrayList<>();
        for (int at = dest; at != -1; at = prev[at]) path.add(0, at);
        return path;
    }

    // ── BFS Connectivity Check ────────────────────────────────────────────

    /** Returns true if all cities are reachable from city 0. */
    public boolean isConnected() {
        boolean[] visited = new boolean[numCities];
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(0);
        visited[0] = true;
        int count = 1;
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < numCities; v++) {
                if (adjMatrix[u][v] > 0 && !visited[v]) {
                    visited[v] = true;
                    queue.offer(v);
                    count++;
                }
            }
        }
        return count == numCities;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public int      getNumCities()        { return numCities; }
    public String[] getCityNames()        { return cityNames; }
    public int[][]  getAdjMatrix()        { return adjMatrix; }
    public String   getCityName(int i)    { return cityNames[i]; }
    public int      getWeight(int u, int v) { return adjMatrix[u][v]; }
}
