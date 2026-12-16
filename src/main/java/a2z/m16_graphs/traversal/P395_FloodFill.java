package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * =====================================================================================
 * #395 Flood fill algorithm
 * https://takeuforward.org/practice/dsa/flood-fill-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   From (sr, sc), recolour that pixel and every 4-directionally connected pixel of the
 *   SAME ORIGINAL colour to newColor.
 *     [[1,1,0],[1,0,1]], sr=0, sc=0, newColor=3  ->  [[3,3,0],[3,0,1]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "DFS/BFS from the start over cells with the original colour, painting as I go. The
 *  painting itself acts as the visited marker. Edge case: if newColor == original, return
 *  immediately, or I'd loop forever revisiting cells."
 * Both O(n * m).
 * =====================================================================================
 */
public class P395_FloodFill {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — DFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I remember the original colour, return early if it equals the new colour, and DFS:
    // ?    paint the cell, then recurse into the 4 neighbours that are in bounds and still have
    // ?    the original colour. I work on a copy to keep the input untouched. O(n*m)."
    //
    // * DRY RUN: start (0,0) colour 1 -> paint 3 ; (0,1) is 1 -> paint ; (1,0) is 1 -> paint ;
    //          (1,1) is 0 -> stop ; result [[3,3,0],[3,0,1]]
    //
    // * COMPLEXITY: Time O(n * m), Space O(n * m) recursion worst case.
    // =================================================================================
    static int[][] floodFillDfs(int[][] image, int sr, int sc, int newColor) {
        int[][] img = copy(image);
        int orig = img[sr][sc];
        if (orig == newColor) return img;
        dfs(img, sr, sc, orig, newColor);
        return img;
    }

    private static void dfs(int[][] img, int r, int c, int orig, int color) {
        if (r < 0 || c < 0 || r >= img.length || c >= img[0].length || img[r][c] != orig) return;
        img[r][c] = color;                           // paint = mark visited
        for (int d = 0; d < 4; d++) dfs(img, r + DR[d], c + DC[d], orig, color);
    }

    // =================================================================================
    // * APPROACH 2 — BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Same idea iteratively with a queue: paint a cell when enqueuing it. O(n*m)."
    //
    // * DRY RUN (image = [[1,1,0], [1,0,1]], start (0,0), newColor 3)
    //   orig = 1. The start cell is recoloured BEFORE entering the loop, and every cell
    //   is recoloured as it is enqueued rather than when it is dequeued.
    //    dequeue | neighbours matching orig = 1 | enqueued | grid after
    //    (0,0)   | (0,1) and (1,0)              | both     | [[3,3,0],[3,0,1]]
    //    (0,1)   | none — (0,2) is 0, (1,1) is 0| —        | unchanged
    //    (1,0)   | none — (1,1) is 0            | —        | unchanged
    //   -> [[3,3,0], [3,0,1]]. The 1 at (1,2) is untouched: it is not 4-directionally
    //   connected to the start.
    //   Recolouring on ENQUEUE is what prevents a cell being queued twice — by the time
    //   a neighbour looks at it, it no longer equals orig. Recolouring on dequeue
    //   instead would let two neighbours both enqueue the same cell.
    //   The orig == newColor guard at the top is not optional: without it, filling with
    //   the colour already present would never change any cell, so no cell would ever
    //   stop matching orig and the queue would never drain.
    //
    // * COMPLEXITY: Time O(n * m), Space O(n * m).
    // =================================================================================
    static int[][] floodFillBfs(int[][] image, int sr, int sc, int newColor) {
        int[][] img = copy(image);
        int orig = img[sr][sc];
        if (orig == newColor) return img;
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sr, sc});
        img[sr][sc] = newColor;
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int d = 0; d < 4; d++) {
                int r = cur[0] + DR[d], c = cur[1] + DC[d];
                if (r >= 0 && c >= 0 && r < img.length && c < img[0].length && img[r][c] == orig) {
                    img[r][c] = newColor;
                    q.add(new int[]{r, c});
                }
            }
        }
        return img;
    }

    private static int[][] copy(int[][] a) {
        int[][] b = new int[a.length][];
        for (int i = 0; i < a.length; i++) b[i] = a[i].clone();
        return b;
    }

    public static void main(String[] args) {
        int[][] img = {{1, 1, 0}, {1, 0, 1}};
        System.out.println(Arrays.deepToString(floodFillDfs(img, 0, 0, 3)) + " " + Arrays.deepToString(floodFillBfs(img, 0, 0, 3)));
    }
}
