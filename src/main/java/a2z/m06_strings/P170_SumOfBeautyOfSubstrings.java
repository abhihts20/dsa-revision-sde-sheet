package a2z.m06_strings;

/**
 * =====================================================================================
 * #170 Sum of Beauty of All Substrings
 * https://takeuforward.org/practice/dsa/sum-of-beauty-of-all-substrings
 * =====================================================================================
 *
 * PROBLEM
 *   beauty(t) = (highest char frequency) - (lowest NON-ZERO char frequency).
 *   Return the sum of beauty over all substrings of s.
 *     Input : "aabcb"  ->  Output: 5
 *       substrings with non-zero beauty: "aab"(1) "aabc"(1) "aabcb"(1) "abcb"(1) "bcb"(1)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: for each substring recount frequencies from scratch, O(n^3).
 *    Better/optimal: fix the start i and extend j, updating ONE frequency per step; then
 *    beauty is a scan of 26 counts, O(26 * n^2)."
 * 2. Constraint hint: n <= 500 typically, so O(26 n^2) ≈ 6.5M operations is the intended
 *    solution.
 * 3. Approaches at a glance:
 *    | Approach                        | Time         | Space |
 *    |---------------------------------|--------------|-------|
 *    | Recount per substring           | O(n^3)       | O(1)  |
 *    | Incremental freq per start      | O(26 * n^2)  | O(1)  |
 * =====================================================================================
 */
public class P170_SumOfBeautyOfSubstrings {

    // =================================================================================
    // * APPROACH 1 — BRUTE: recount frequencies for every substring
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each substring i..j I build a fresh 26-count array, then take max minus
    // ?    minimum non-zero. O(n^2) substrings times O(n) counting: O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static int beautySumBrute(String s) {
        int n = s.length(), total = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                int[] f = new int[26];
                for (int k = i; k <= j; k++) f[s.charAt(k) - 'a']++;
                total += beauty(f);
            }
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: incremental frequencies for each start
    // =================================================================================
    // ? INTUITION
    // ?   For a fixed start i, substring i..j+1 = substring i..j plus one character. So keep
    // ?   one frequency array per start and increment a single count as j grows.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I fix the starting index i and extend the end j one character at a time,
    // ?    incrementing that character's count in a 26-size array, instead of recounting.
    // ?    After each extension, I scan the 26 counts for the max and the minimum non-zero
    // ?    count and add the difference. O(26 * n^2) time and O(1) space."
    //
    // * DRY RUN ("aabcb"), start i = 0
    //   j | substring | freq (a,b,c) | max-min | running total
    //   0 | a         | 1,0,0        |   0     | 0
    //   1 | aa        | 2,0,0        |   0     | 0
    //   2 | aab       | 2,1,0        |   1     | 1
    //   3 | aabc      | 2,1,1        |   1     | 2
    //   4 | aabcb     | 2,2,1        |   1     | 3
    //   start 1: "abcb" -> 1 (total 4) ; start 2: "bcb" -> 1 (total 5) ; others 0
    //   Answer 5
    //
    // * COMPLEXITY: Time O(26 * n^2), Space O(26) = O(1).
    // =================================================================================
    static int beautySum(String s) {
        int n = s.length(), total = 0;
        for (int i = 0; i < n; i++) {
            int[] f = new int[26];                   // frequencies of s[i..j]
            for (int j = i; j < n; j++) {
                f[s.charAt(j) - 'a']++;              // extend by one character
                total += beauty(f);
            }
        }
        return total;
    }

    private static int beauty(int[] f) {
        int max = 0, min = Integer.MAX_VALUE;
        for (int c : f) {
            if (c > 0) {                             // only characters present
                max = Math.max(max, c);
                min = Math.min(min, c);
            }
        }
        return max - min;
    }

    public static void main(String[] args) {
        System.out.println("Brute      : " + beautySumBrute("aabcb"));                   // 5
        System.out.println("Incremental: " + beautySum("aabcb") + " " + beautySum("aabcbaa")); // 5 17
    }
}
