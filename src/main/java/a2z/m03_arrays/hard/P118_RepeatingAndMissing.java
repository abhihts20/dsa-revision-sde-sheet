package a2z.m03_arrays.hard;

import java.util.Arrays;

/**
 * =====================================================================================
 * #118 Find the repeating and missing number
 * https://takeuforward.org/practice/dsa/find-the-repeating-and-missing-number
 * =====================================================================================
 *
 * PROBLEM
 *   An array of size n should contain 1..n exactly once, but one value A appears twice
 *   and one value B is missing. Return [A, B] WITHOUT modifying the array.
 *     Input : [4, 3, 6, 2, 1, 1]
 *     Output: [1, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Can I modify the array?" (No, so the in-place sign-marking trick is
 *    out.) "n up to 1e5 or more?" Sums of squares need long.
 *
 * 2. Progression:
 *    "Brute: for every value 1..n, count it, O(n^2). Better: a frequency array, O(n)
 *     time and O(n) space. Optimal #1: two equations from sum and sum of squares, O(n)
 *     time and O(1) space. Optimal #2: XOR plus splitting by a set bit, O(n) and O(1),
 *     with no overflow concerns."
 *
 * 3. KEY INSIGHT (math): "Compare the actual array with the ideal 1..n:
 *       S  - Sn  = A - B             (sum difference)
 *       S2 - S2n = A^2 - B^2 = (A - B)(A + B)
 *     Two equations, two unknowns."
 *
 * 4. KEY INSIGHT (XOR): "XOR of the array with 1..n leaves A ^ B. A set bit of A ^ B
 *    is a bit where A and B differ, so it splits all numbers into two groups that
 *    separate A from B."
 *
 * 5. Approaches at a glance:
 *    | Approach                   | Time   | Space |
 *    |----------------------------|--------|-------|
 *    | Count each value           | O(n^2) | O(1)  |
 *    | Frequency array            | O(n)   | O(n)  |
 *    | Sum & sum-of-squares       | O(n)   | O(1)  |
 *    | XOR + bit grouping         | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P118_RepeatingAndMissing {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count each value from 1 to n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each value v from 1 to n, I count its occurrences. Count 2 means it's the
    // ?    repeating number, count 0 means it's missing. I stop once I have both.
    // ?    O(n^2) time, O(1) space."
    //
    // * DRY RUN ([4,3,6,2,1,1]): v=1 count 2 -> A=1 ; v=2..4 count 1 ; v=5 count 0 -> B=5
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int[] findBrute(int[] nums) {
        int n = nums.length, repeating = -1, missing = -1;
        for (int v = 1; v <= n; v++) {
            int cnt = 0;
            for (int x : nums) if (x == v) cnt++;
            if (cnt == 2) repeating = v;
            else if (cnt == 0) missing = v;
            if (repeating != -1 && missing != -1) break;
        }
        return new int[]{repeating, missing};
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: frequency (hash) array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Values are in 1..n, so an int array of size n+1 works as a hash map. One pass
    // ?    counts, a second pass finds the value with count 2 and the one with count 0.
    // ?    O(n) time, O(n) space."
    //
    // * DRY RUN: freq[1]=2, freq[2..4]=1, freq[5]=0, freq[6]=1 -> [1, 5]
    // * COMPLEXITY: Time O(2n), Space O(n).
    // =================================================================================
    static int[] findHash(int[] nums) {
        int n = nums.length;
        int[] freq = new int[n + 1];
        for (int x : nums) freq[x]++;
        int repeating = -1, missing = -1;
        for (int v = 1; v <= n; v++) {
            if (freq[v] == 2) repeating = v;
            else if (freq[v] == 0) missing = v;
        }
        return new int[]{repeating, missing};
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #1: two equations (sum and sum of squares)
    // =================================================================================
    // ? INTUITION
    // ?   Let A = repeating, B = missing. Compared with the perfect array 1..n:
    // ?     S  - Sn  = A - B                          ... (1)   val1
    // ?     S2 - S2n = A^2 - B^2 = (A - B)(A + B)     ... (2)   val2
    //   => A + B = val2 / val1
    //   => A = ((A - B) + (A + B)) / 2,  B = A - (A - B)
    //   Use long: the sum of squares for n = 1e5 is ~3.3e14.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Let the repeating number be A and the missing number B. If I subtract the
    // ?    expected sum n(n+1)/2 from the actual sum, I get A - B, because A is counted
    // ?    extra and B is absent. That's one equation. For a second one I do the same with
    // ?    sums of squares: actual minus expected is A^2 - B^2, which factors to
    // ?    (A - B)(A + B). Dividing by A - B gives A + B. From A - B and A + B I solve
    // ?    A = (sum of both) / 2 and B = A - (A - B). It's O(n) time and O(1) space; I use
    // ?    long to avoid overflow in the square sums."
    //
    // * DRY RUN ([4, 3, 6, 2, 1, 1], n = 6)
    //   Sn  = 21,  S  = 17            -> val1 = A - B = 17 - 21 = -4
    //   S2n = 91,  S2 = 16+9+36+4+1+1 = 67 -> val2 = 67 - 91 = -24
    //   A + B = -24 / -4 = 6
    //   A = (-4 + 6) / 2 = 1,  B = 1 - (-4) = 5   -> [1, 5]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int[] findMath(int[] nums) {
        long n = nums.length;
        long sn = n * (n + 1) / 2;                   // expected sum 1..n
        long s2n = n * (n + 1) * (2 * n + 1) / 6;    // expected sum of squares 1..n
        long s = 0, s2 = 0;
        for (int x : nums) {
            s += x;                                  // actual sum
            s2 += (long) x * x;                      // actual sum of squares
        }
        long val1 = s - sn;                          // A - B
        long val2 = (s2 - s2n) / val1;               // (A^2 - B^2)/(A - B) = A + B
        long a = (val1 + val2) / 2;                  // repeating
        long b = a - val1;                           // missing
        return new int[]{(int) a, (int) b};
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL #2: XOR with bit grouping (no overflow risk)
    // =================================================================================
    // ? INTUITION
    // ?   1. xr = XOR of all array elements AND all numbers 1..n.
    // ?      Every number that appears exactly once in both cancels. A appears 3 times in
    // ?      total (twice in the array, once in 1..n) -> survives once; B appears once
    // ?      (only in 1..n) -> survives. So xr = A ^ B, and xr != 0 since A != B.
    // ?   2. Pick any set bit of xr (the rightmost: xr & -xr). A and B differ at that bit.
    // ?   3. Split ALL numbers (array + 1..n) into two groups by that bit and XOR each
    // ?      group. Pairs cancel inside each group, leaving A in one group and B in the
    // ?      other (call them zero and one).
    // ?   4. We don't know which is which, so count occurrences of 'zero' in the array:
    // ?      if it appears twice it's the repeating one.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With XOR: if I XOR all array elements with all numbers from 1 to n, everything
    // ?    cancels except A and B, so I get A ^ B. Since A and B are different, that
    // ?    result has at least one set bit, where A has a 1 and B has a 0 or vice versa. I
    // ?    take the rightmost set bit and split every number, from both the array and
    // ?    1..n, into two groups by that bit. XOR-ing each group cancels the pairs and
    // ?    leaves A in one group and B in the other. To know which is the repeating one, I
    // ?    count one of them in the array. O(n) time, O(1) space, and no overflow at all."
    //
    // * DRY RUN ([4, 3, 6, 2, 1, 1], n = 6)
    //   xr = (4^3^6^2^1^1) ^ (1^2^3^4^5^6) = 1 ^ 5 = 4 (binary 100)
    //   bit = 4
    //   group "bit set"   : array {4,6}, range {4,5,6}       -> XOR = 4^6^4^5^6 = 5
    //   group "bit clear" : array {3,2,1,1}, range {1,2,3}   -> XOR = 3^2^1^1^1^2^3 = 1
    //   count of 1 in array = 2 -> repeating = 1, missing = 5   -> [1, 5]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int[] findXor(int[] nums) {
        int n = nums.length;
        int xr = 0;
        for (int i = 0; i < n; i++) {
            xr ^= nums[i];                           // array elements
            xr ^= (i + 1);                           // numbers 1..n
        }
        int bit = xr & -xr;                          // rightmost set bit: A and B differ here
        int one = 0, zero = 0;
        for (int i = 0; i < n; i++) {
            if ((nums[i] & bit) != 0) one ^= nums[i];   // group by the differing bit
            else zero ^= nums[i];
            if (((i + 1) & bit) != 0) one ^= (i + 1);
            else zero ^= (i + 1);
        }
        int cnt = 0;
        for (int x : nums) if (x == zero) cnt++;     // which one repeats?
        return cnt == 2 ? new int[]{zero, one} : new int[]{one, zero};
    }

    public static void main(String[] args) {
        int[] a = {4, 3, 6, 2, 1, 1};
        System.out.println("Brute: " + Arrays.toString(findBrute(a))); // [1, 5]
        System.out.println("Hash : " + Arrays.toString(findHash(a)));  // [1, 5]
        System.out.println("Math : " + Arrays.toString(findMath(a)));  // [1, 5]
        System.out.println("XOR  : " + Arrays.toString(findXor(a)));   // [1, 5]
    }
}
