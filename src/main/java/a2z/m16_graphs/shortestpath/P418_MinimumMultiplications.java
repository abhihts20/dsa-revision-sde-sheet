package a2z.m16_graphs.shortestpath;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * =====================================================================================
 * #418 Minimum multiplications to reach end
 * https://takeuforward.org/practice/dsa/minimum-multiplications-to-reach-end
 * =====================================================================================
 *
 * PROBLEM
 *   Each step: start = (start * arr[i]) % 100000 for any i. Fewest steps to reach end,
 *   or -1.
 *     arr = [3,4,65], start = 7, end = 66175  ->  4   (7 -> 21 -> 63 -> 4095 -> 66175)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Hidden graph: the nodes are the numbers 0..99999 (because of the mod), and each node
 *  has edges to (x * a) % 100000 for every a. All edges cost 1 step, so BFS finds the
 *  minimum. There are at most 10^5 states, so it's O(10^5 * |arr|) regardless of input."
 * (Striver uses Dijkstra with a queue; with unit weights that is exactly BFS.)
 * =====================================================================================
 */
public class P418_MinimumMultiplications {

    static final int MOD = 100000;

    // =================================================================================
    // * APPROACH — BFS over residues
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist[] of size 10^5 filled with -1, dist[start] = 0. BFS: pop x; for each a, y =
    // ?    x*a % MOD; if unvisited, dist[y] = dist[x] + 1; if y == end, return it; enqueue it.
    // ?    If start == end, the answer is 0. If BFS finishes, -1. O(MOD * n) time, O(MOD)
    // ?    space."
    //
    // * DRY RUN: 7 -> {21, 28, 455} (1) ; 21 -> {63, 84, 1365} (2) ; 63 -> {..., 4095} (3) ;
    //   4095 * 65 = 266175 % 100000 = 66175 (4) -> answer 4
    //
    // * COMPLEXITY: Time O(100000 * n), Space O(100000).
    // =================================================================================
    static int minimumMultiplications(int[] arr, int start, int end) {
        if (start == end) return 0;
        int[] dist = new int[MOD];
        Arrays.fill(dist, -1);
        dist[start] = 0;
        Queue<Integer> q = new ArrayDeque<>();
        q.add(start);
        while (!q.isEmpty()) {
            int x = q.poll();
            for (int a : arr) {
                int y = (int) ((long) x * a % MOD);  // long to avoid overflow
                if (dist[y] == -1) {
                    dist[y] = dist[x] + 1;
                    if (y == end) return dist[y];
                    q.add(y);
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(minimumMultiplications(new int[]{3, 4, 65}, 7, 66175));   // 4
        System.out.println(minimumMultiplications(new int[]{2, 5, 7}, 3, 30));       // 2
    }
}
