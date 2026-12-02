package a2z.m18_tries;

/**
 * =====================================================================================
 * #496 Maximum XOR of two numbers in an array   (+ #491 bit prerequisites)
 * https://takeuforward.org/practice/dsa/maximum-xor-of-two-numbers-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *     [3, 10, 5, 25, 2, 8]  ->  28   (5 ^ 25)
 *
 * -------------------------------------------------------------------------------------
 * BIT PREREQUISITES (#491)
 * -------------------------------------------------------------------------------------
 *   - The i-th bit of x: (x >> i) & 1. Read from the MSB (bit 31 or 30) down to the LSB.
 *   - XOR of bits is 1 iff they differ.
 *   - Greedy: a 1 at a higher bit outweighs ALL lower bits combined (2^k > 2^k - 1), so to
 *     maximise x ^ y, decide bits from the top, choosing the opposite bit whenever possible.
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: all pairs, O(n^2).
 * OPTIMAL: binary trie of all numbers (32 levels, 2 children). For each x, walk from the
 *   MSB trying to go to the OPPOSITE bit; if it exists, that bit of the XOR is 1. O(32 n).
 * =====================================================================================
 */
public class P496_MaximumXorTwoNumbers {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all pairs
    // =================================================================================
    static int brute(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++) best = Math.max(best, a[i] ^ a[j]);
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary trie + greedy opposite bits
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Insert every number's 31 bits (bit 30 down to 0; inputs are non-negative). Then for
    // ?    each x: at bit i, if x's bit is b, prefer the child 1 - b. If it exists, set bit i
    // ?    in the result and go there; otherwise follow b. The max over all x is the answer.
    // ?    O(31 n) time, O(31 n) nodes."
    //
    // * DRY RUN (x = 5 = 00101, best partner 25 = 11001): bit4: 5 has 0 -> go to 1 (25 has it)
    //   -> +16 ; bit3: 5 has 0 -> want 1 -> 25 has 1 -> +8 ; bit2: 5 has 1 -> want 0 -> 25 has 0
    //   -> +4 ; bit1: want 1, only 0 exists below -> +0 ; bit0: 5 has 1, want 0, 25 has 1 -> +0
    //   -> 28
    // =================================================================================
    static class BitTrie {
        static class Node {
            Node[] c = new Node[2];
        }

        final Node root = new Node();

        void insert(int x) {
            Node cur = root;
            for (int i = 30; i >= 0; i--) {
                int b = (x >> i) & 1;
                if (cur.c[b] == null) cur.c[b] = new Node();
                cur = cur.c[b];
            }
        }

        int maxXor(int x) {
            Node cur = root;
            int res = 0;
            for (int i = 30; i >= 0; i--) {
                int b = (x >> i) & 1;
                if (cur.c[1 - b] != null) {          // opposite bit available -> XOR bit = 1
                    res |= 1 << i;
                    cur = cur.c[1 - b];
                } else {
                    cur = cur.c[b];
                }
            }
            return res;
        }
    }

    static int optimal(int[] a) {
        BitTrie t = new BitTrie();
        for (int x : a) t.insert(x);
        int best = 0;
        for (int x : a) best = Math.max(best, t.maxXor(x));
        return best;
    }

    public static void main(String[] args) {
        int[] a = {3, 10, 5, 25, 2, 8};
        System.out.println(brute(a) + " " + optimal(a));   // 28 28
    }
}
