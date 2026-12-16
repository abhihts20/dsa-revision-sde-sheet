package a2z.m16_graphs.mst;

/**
 * =====================================================================================
 * #426 Disjoint Set (Union-Find)
 * https://takeuforward.org/practice/dsa/disjoint-set-
 * =====================================================================================
 *
 * PROBLEM
 *   Implement unionByRank, unionBySize and find(u, v), which reports whether u and v are
 *   in the same set.
 *     DisjointSet(5), unionByRank(0,1), unionBySize(2,3), find(0,1), find(1,2)
 *       -> [null, null, null, true, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY DSU? "It answers 'are u and v connected?' on a graph that only GAINS edges, in
 * near-constant time, without re-running BFS/DFS each time (dynamic connectivity)."
 *
 * Evolution:
 *   1. Naive parent array: find walks up to the root, O(n) worst case (a chain).
 *   2. + Union by RANK (attach the shorter tree under the taller) or by SIZE (attach the
 *      smaller set under the larger): height O(log n).
 *   3. + Path compression (point every visited node straight at the root): with ranks,
 *      amortised O(α(n)), the inverse Ackermann function, which is < 5 for any practical n.
 *
 * Rank vs size: rank is an upper bound on height (it isn't updated by compression); size
 * is the exact component size, often more useful (e.g. "largest island").
 * =====================================================================================
 */
public class P426_DisjointSet {

    // =================================================================================
    // * APPROACH 1 — Naive DSU (no balancing, no compression)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "parent[x] = x initially; union sets parent[root(u)] =
    // ?   root(v). A sequence of unions can build a chain, making find O(n)."
    //
    // * DRY RUN (NaiveDSU(5), then union(0,1), union(1,2), union(2,3), union(3,4))
    //   union sets parent[root(u)] = root(v) with no balancing at all, and root() does
    //   no path compression on the way up.
    //    operation   | parent after
    //    (initial)   | [0, 1, 2, 3, 4]
    //    union(0,1)  | [1, 1, 2, 3, 4]
    //    union(1,2)  | [1, 2, 2, 3, 4]
    //    union(2,3)  | [1, 2, 3, 3, 4]
    //    union(3,4)  | [1, 2, 3, 4, 4]
    //   Now root(0) walks 0 -> 1 -> 2 -> 3 -> 4, four hops for a five-element set: the
    //   structure has degenerated into a linked list.
    //   That is the failure this class exists to demonstrate. Each find is O(n) instead
    //   of O(log n), so n operations cost O(n^2). Union by rank or size prevents the
    //   chain from forming (the shallower tree always hangs under the deeper one), and
    //   path compression flattens whatever chain does form on the first traversal —
    //   together they give the near-constant O(alpha(n)) the real implementation above
    //   achieves.
    //
    // =================================================================================
    static class NaiveDSU {
        final int[] parent;

        NaiveDSU(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int root(int x) {
            while (parent[x] != x) x = parent[x];
            return x;
        }

        void union(int u, int v) {
            parent[root(u)] = root(v);
        }

        boolean find(int u, int v) {
            return root(u) == root(v);
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: union by rank / size + path compression
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "findParent(x): if x is its own parent, it's the root; otherwise
    // ?    parent[x] = findParent(parent[x]). That's path compression, so the next query is
    // ?    O(1).
    // ?    unionByRank(u, v): get both roots; if equal, do nothing. Otherwise attach the
    // ?    lower-rank root under the higher; if the ranks are equal, pick one and increase
    // ?    its rank by 1.
    // ?    unionBySize: attach the smaller-size root under the larger and add the sizes.
    // ?    Both give amortised O(α(n)) per operation."
    //
    // * DRY RUN
    //   unionByRank(0,1): roots 0, 1, equal ranks -> parent[1] = 0, rank[0] = 1
    //   unionBySize(2,3): sizes 1, 1 -> parent[3] = 2, size[2] = 2
    //   find(0,1): root 0 == root 0 -> true ; find(1,2): 0 vs 2 -> false
    //
    // * COMPLEXITY: Time O(α(n)) amortised per op, Space O(n).
    // =================================================================================
    static class DisjointSet {
        final int[] parent, rank, size;

        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int findParent(int x) {
            if (parent[x] == x) return x;
            return parent[x] = findParent(parent[x]);   // path compression
        }

        void unionByRank(int u, int v) {
            int pu = findParent(u), pv = findParent(v);
            if (pu == pv) return;
            if (rank[pu] < rank[pv]) parent[pu] = pv;
            else if (rank[pu] > rank[pv]) parent[pv] = pu;
            else {
                parent[pv] = pu;
                rank[pu]++;                          // height grows only on a tie
            }
        }

        void unionBySize(int u, int v) {
            int pu = findParent(u), pv = findParent(v);
            if (pu == pv) return;
            if (size[pu] < size[pv]) {
                parent[pu] = pv;
                size[pv] += size[pu];
            } else {
                parent[pv] = pu;
                size[pu] += size[pv];
            }
        }

        boolean find(int u, int v) {
            return findParent(u) == findParent(v);
        }
    }

    public static void main(String[] args) {
        DisjointSet ds = new DisjointSet(5);
        ds.unionByRank(0, 1);
        ds.unionBySize(2, 3);
        System.out.println(ds.find(0, 1) + " " + ds.find(1, 2));   // true false
        NaiveDSU nd = new NaiveDSU(5);
        nd.union(0, 1);
        nd.union(2, 3);
        System.out.println(nd.find(0, 1) + " " + nd.find(1, 2));   // true false
    }
}
