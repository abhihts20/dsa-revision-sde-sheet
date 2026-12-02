package patterns.t14_graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q06 Clone Graph                           PATTERN: traversal + old -> new map (visited)
 * (LeetCode 133)
 * =====================================================================================
 *
 * PROBLEM
 *   Deep-copy a connected undirected graph given one node (each node has val + neighbours).
 *     adjacency [[2,4],[1,3],[2,4],[1,3]] -> an identical but separate graph
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Copying a structure with CYCLES/shared references means traversal plus a map
 * original -> copy. The map doubles as the visited set and lets edges to already-copied
 * nodes reuse the existing copy. (Same as Clone List with Random Pointer, sheet #239.)
 *
 * | Approach                     | Time      | Space |
 * |------------------------------|-----------|-------|
 * | DFS with map (recursive)     | O(V + E)  | O(V)  |
 * | BFS with map (iterative)     | O(V + E)  | O(V)  |
 * =====================================================================================
 */
public class Q06_CloneGraph {

    static class Node {
        int val;
        List<Node> neighbors = new ArrayList<>();
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — DFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "clone(node): if it's already in the map, return its copy (this handles cycles).
    // ?    Else create the copy, put it in the map BEFORE recursing (so cycles find it), then
    // ?    copy.neighbors.add(clone(nb)) for each neighbour. O(V + E)."
    // =================================================================================
    static Node dfs(Node node, Map<Node, Node> map) {
        if (node == null) return null;
        Node c = map.get(node);
        if (c != null) return c;
        c = new Node(node.val);
        map.put(node, c);                             // register before recursing
        for (Node nb : node.neighbors) c.neighbors.add(dfs(nb, map));
        return c;
    }

    // =================================================================================
    // * APPROACH 2 — BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Copy the start node and enqueue it. For each dequeued
    // ?   original, for each neighbour: if it has no copy yet, create one and enqueue it; then
    // ?   link copy(u) -> copy(nb). No recursion-depth risk."
    // =================================================================================
    static Node bfs(Node start) {
        if (start == null) return null;
        Map<Node, Node> map = new HashMap<>();
        map.put(start, new Node(start.val));
        Queue<Node> q = new ArrayDeque<>();
        q.add(start);
        while (!q.isEmpty()) {
            Node u = q.poll();
            for (Node nb : u.neighbors) {
                if (!map.containsKey(nb)) { map.put(nb, new Node(nb.val)); q.add(nb); }
                map.get(u).neighbors.add(map.get(nb));
            }
        }
        return map.get(start);
    }

    static Node build(int[][] adj) {
        Node[] nodes = new Node[adj.length + 1];
        for (int i = 1; i <= adj.length; i++) nodes[i] = new Node(i);
        for (int i = 1; i <= adj.length; i++) for (int v : adj[i - 1]) nodes[i].neighbors.add(nodes[v]);
        return nodes[1];
    }

    static String describe(Node start, Node original) {   // adjacency + a check that no node is shared
        Map<Integer, List<Integer>> out = new TreeMap<>();
        Map<Node, Boolean> seen = new HashMap<>();
        Queue<Node> q = new ArrayDeque<>();
        q.add(start);
        seen.put(start, true);
        boolean shared = start == original;
        while (!q.isEmpty()) {
            Node u = q.poll();
            List<Integer> l = new ArrayList<>();
            for (Node nb : u.neighbors) { l.add(nb.val); if (!seen.containsKey(nb)) { seen.put(nb, true); q.add(nb); } }
            out.put(u.val, l);
        }
        return out + (shared ? " (SHARED!)" : " (deep copy)");
    }

    public static void main(String[] args) {
        Node g = build(new int[][]{{2, 4}, {1, 3}, {2, 4}, {1, 3}});
        System.out.println(describe(dfs(g, new HashMap<>()), g));
        System.out.println(describe(bfs(g), g));
    }
}
