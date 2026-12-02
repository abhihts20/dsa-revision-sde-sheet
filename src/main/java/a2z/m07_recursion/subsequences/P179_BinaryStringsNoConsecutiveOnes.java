package a2z.m07_recursion.subsequences;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #179 Generate Binary Strings Without Consecutive 1s
 * https://takeuforward.org/practice/dsa/generate-binary-strings-without-consecutive-1s
 * =====================================================================================
 *
 * PROBLEM
 *   Return, in lexicographic order, all binary strings of length n with no two adjacent 1s.
 *     Input : n = 2  ->  Output: ["00", "01", "10"]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: all 2^n strings, filter out those containing '11'. Optimal:
 *    backtracking that only places '1' when the previous char isn't '1'. Every leaf is
 *    valid."
 * 2. Lexicographic order comes for free by trying '0' before '1'.
 * 3. Count of answers = Fib(n + 2) (like 'Climbing Stairs'): f(n) = f(n-1) [ends in 0]
 *    + f(n-2) [ends in 01]. Mention this as an insight.
 * 4. Approaches at a glance:
 *    | Approach              | Time                | Space |
 *    |-----------------------|---------------------|-------|
 *    | All 2^n + filter      | O(2^n * n)          | O(n)  |
 *    | Pruned backtracking   | O(Fib(n+2) * n)     | O(n)  |
 * =====================================================================================
 */
public class P179_BinaryStringsNoConsecutiveOnes {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every bitmask, keep those without "11"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are 2^n binary strings. For each mask from 0 to 2^n - 1, written as an
    // ?    n-bit string, a number has adjacent ones iff (mask & (mask >> 1)) != 0. Counting
    // ?    up gives lexicographic order. O(2^n * n)."
    //
    // * DRY RUN (n=2): 00 ✓, 01 ✓, 10 ✓, 11 ✗ (11 & 01 != 0)
    // * COMPLEXITY: Time O(2^n * n), Space O(n).
    // =================================================================================
    static List<String> generateBrute(int n) {
        List<String> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            if ((mask & (mask >> 1)) != 0) continue;     // some bit and its neighbour are both 1
            StringBuilder sb = new StringBuilder();
            for (int b = n - 1; b >= 0; b--) sb.append((mask >> b) & 1);   // MSB first
            res.add(sb.toString());
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: backtracking that never creates "11"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the string left to right. At each position I can always place '0'. I can
    // ?    place '1' only if the previous character isn't '1'. Trying '0' first gives
    // ?    lexicographic order. Since invalid prefixes are never created, the work is
    // ?    proportional to the number of answers, which grows like Fibonacci."
    //
    // * DRY RUN (n = 3)
    //   ""
    //   ├─ "0" ─┬─ "00" ─┬─ "000" ✓
    //   │       │        └─ "001" ✓
    //   │       └─ "01" ─── "010" ✓        ("011" blocked)
    //   └─ "1" ─── "10" ─┬─ "100" ✓        ("11" blocked)
    //                     └─ "101" ✓
    //
    // * COMPLEXITY: Time O(Fib(n+2) * n), Space O(n) recursion.
    // =================================================================================
    static List<String> generate(int n) {
        List<String> res = new ArrayList<>();
        build(new char[n], 0, res);
        return res;
    }

    private static void build(char[] cur, int pos, List<String> res) {
        if (pos == cur.length) {
            res.add(new String(cur));
            return;
        }
        cur[pos] = '0';                              // '0' is always allowed
        build(cur, pos + 1, res);
        if (pos == 0 || cur[pos - 1] != '1') {       // '1' only if previous isn't '1'
            cur[pos] = '1';
            build(cur, pos + 1, res);
        }
    }

    public static void main(String[] args) {
        System.out.println("Brute    : " + generateBrute(2)); // [00, 01, 10]
        System.out.println("Backtrack: " + generate(2));      // [00, 01, 10]
        System.out.println("n=3      : " + generate(3));      // [000, 001, 010, 100, 101]
    }
}
