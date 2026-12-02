package patterns.t08_bitmanipulation;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * PATTERN GUIDE — BIT MANIPULATION
 * =====================================================================================
 *
 * | # | Pattern / trick                  | Use                                                |
 * |---|----------------------------------|----------------------------------------------------|
 * | 1 | XOR cancellation                 | x^x = 0, x^0 = x, commutative: find the odd-one-out|
 * |   |                                  | / missing number / swap without a temp             |
 * | 2 | x & (x - 1) clears lowest set bit| count bits (Kernighan), power of two, bit DP       |
 * |   | x & -x isolates lowest set bit   | split into groups (Single Number III), Fenwick tree|
 * | 3 | Bitmask as a set                 | 2^n subsets, state compression for DP / visited     |
 * |   |                                  | sets, "letters used in a word" (26 bits)            |
 * | 4 | Bit-by-bit construction          | add without '+', reverse bits, divide, max XOR     |
 * |   |                                  | (greedy from the MSB)                              |
 *
 * CHEAT SHEET
 *   test bit i : (x >> i) & 1        set : x | (1 << i)     clear : x & ~(1 << i)
 *   toggle     : x ^ (1 << i)        lowest set bit : x & -x
 *   n-bit mask : (1 << n) - 1        is power of 2 : x > 0 && (x & (x-1)) == 0
 *   Java: >> is arithmetic (keeps the sign), >>> is logical (fills with 0). Use >>> for
 *   unsigned walks.
 *
 * WHERE THESE APPEAR IN THE SHEET: #245-#257 (bit checks, single number I/II/III,
 *   divide, power set, xor range), #496-#497 XOR trie.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Counting Bits                     -> x & (x-1) / x >> 1 DP
 *   Q02 Sum of Two Integers (no + or -)   -> bit-by-bit addition
 *   Q03 Maximum Product of Word Lengths   -> bitmask as a set
 *   Q04 Reverse Bits                      -> bit construction / divide and conquer masks
 * =====================================================================================
 */
public class PatternGuide {

    // * PATTERN 1 — XOR: the element appearing once when all others appear twice
    static int singleNumber(int[] a) {
        int x = 0;
        for (int v : a) x ^= v;                       // pairs cancel
        return x;
    }

    // * PATTERN 2 — Kernighan: each iteration removes the lowest set bit
    static int popcount(int x) {
        int c = 0;
        while (x != 0) { x &= x - 1; c++; }
        return c;
    }

    // * PATTERN 3 — enumerate subsets with masks
    static List<List<Integer>> subsets(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s.add(a[i]);
            out.add(s);
        }
        return out;
    }

    // * PATTERN 3b — iterate over all SUBMASKS of a mask (used in subset DP): O(3^n) total
    static int countSubmasks(int mask) {
        int c = 0;
        for (int sub = mask; ; sub = (sub - 1) & mask) {
            c++;
            if (sub == 0) break;
        }
        return c;
    }

    public static void main(String[] args) {
        System.out.println(singleNumber(new int[]{4, 1, 2, 1, 2}));      // 4
        System.out.println(popcount(0b1011));                            // 3
        System.out.println(subsets(new int[]{1, 2}));                    // [[], [1], [2], [1, 2]]
        System.out.println(countSubmasks(0b101));                        // 4
        System.out.println((12 & -12) + " " + ((16 & 15) == 0));         // 4 true
    }
}
