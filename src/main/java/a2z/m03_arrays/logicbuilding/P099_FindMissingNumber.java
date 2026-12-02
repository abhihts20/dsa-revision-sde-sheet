package a2z.m03_arrays.logicbuilding;

/**
 * =====================================================================================
 * #99 Find missing number
 * https://takeuforward.org/practice/dsa/find-missing-number
 * =====================================================================================
 *
 * PROBLEM
 *   An array of n DISTINCT numbers is taken from the range 0..n (n+1 possible values).
 *   Return the one value in that range that is missing.
 *     Input : [3, 0, 1]   (n = 3, range 0..3)
 *     Output: 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Range is 0..n (or 1..n)?" "All distinct?" "Overflow?"
 *
 * 2. Progression:
 *    "Brute: for each candidate, search the array, O(n^2). Better: a boolean 'present'
 *     array, O(n) time and O(n) space. Optimal: math. Either the expected sum minus the
 *     actual sum, or XOR of all indices and values, both O(n) time and O(1) space. XOR
 *     is preferred because it can't overflow."
 *
 * 3. KEY INSIGHT:
 *    "I know exactly which values SHOULD be present. Any operation that can 'cancel'
 *     present values (subtraction or XOR) leaves only the missing one."
 *
 * 4. Pattern recognition: XOR cancellation also solves Single Number (#252) and
 *    Repeating & Missing (#118).
 *
 * 5. Approaches at a glance:
 *    | Approach          | Time   | Space |
 *    |-------------------|--------|-------|
 *    | Search each value | O(n^2) | O(1)  |
 *    | Presence array    | O(n)   | O(n)  |
 *    | Sum formula       | O(n)   | O(1)  |
 *    | XOR               | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P099_FindMissingNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear search for every candidate
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each candidate value from 0 to n, I scan the array to see if it's present.
    // ?    The first one that isn't is the answer. That's O(n^2) time, O(1) space."
    //
    // * DRY RUN ([3,0,1]): 0 found, 1 found, 2 NOT found -> 2
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int missingBrute(int[] nums) {
        int n = nums.length;
        for (int cand = 0; cand <= n; cand++) {
            boolean found = false;
            for (int x : nums) {
                if (x == cand) {
                    found = true;
                    break;
                }
            }
            if (!found) return cand;                // this value never appeared
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: presence (hash) array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Values are in 0..n, so I can use a boolean array of size n+1 as a hash table.
    // ?    I mark each value I see, then scan for the unmarked index. O(n) time, but O(n)
    // ?    extra space."
    //
    // * DRY RUN ([3,0,1]): present = [T, T, F, T] -> index 2
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int missingHash(int[] nums) {
        int n = nums.length;
        boolean[] present = new boolean[n + 1];
        for (int x : nums) present[x] = true;       // mark seen values
        for (int i = 0; i <= n; i++) {
            if (!present[i]) return i;              // the unmarked one is missing
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #1: sum formula
    // =================================================================================
    // ? INTUITION
    // ?   Sum of 0..n = n(n+1)/2. The array's sum is that minus the missing value.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If no number were missing, the sum would be n(n+1)/2. The actual sum is short
    // ?    by exactly the missing number, so the answer is expected minus actual. I use a
    // ?    long so the sum doesn't overflow for large n. O(n) time and O(1) space."
    //
    // * DRY RUN ([3,0,1], n=3): expected = 3*4/2 = 6, actual = 4 -> 2
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int missingSum(int[] nums) {
        long n = nums.length;
        long expected = n * (n + 1) / 2;            // 0 + 1 + ... + n
        long actual = 0;
        for (int x : nums) actual += x;
        return (int) (expected - actual);           // shortfall = missing value
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL #2: XOR
    // =================================================================================
    // ? INTUITION
    // ?   XOR facts: a ^ a = 0, a ^ 0 = a, and XOR is commutative/associative.
    // ?   XOR every value 0..n with every array element. Each present value appears
    // ?   twice (once from the range, once from the array) and cancels. The missing value
    // ?   appears once and survives.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid any overflow concern, I use XOR. I XOR together all numbers 0 to n and
    // ?    all array elements. Every number that's present shows up twice and cancels to
    // ?    zero; the missing one shows up only once, so it's the result. I can do it in
    // ?    one loop: start with n, and for each index i XOR in i and nums[i]. O(n) time,
    // ?    O(1) space, no overflow."
    //
    // * DRY RUN  ([3, 0, 1], n = 3)
    //   xor = 3
    //   i=0: xor ^= 0 ^ 3  -> 3 ^ 0 ^ 3 = 0
    //   i=1: xor ^= 1 ^ 0  -> 0 ^ 1 ^ 0 = 1
    //   i=2: xor ^= 2 ^ 1  -> 1 ^ 2 ^ 1 = 2   -> answer 2
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: missing 0 ([1]) -> 0; missing n ([0]) -> 1.
    // =================================================================================
    static int missingXor(int[] nums) {
        int n = nums.length;
        int xor = n;                                // indices only reach n-1, so add n here
        for (int i = 0; i < n; i++) {
            xor ^= i ^ nums[i];                     // cancel index with value
        }
        return xor;
    }

    public static void main(String[] args) {
        int[] a = {3, 0, 1};
        System.out.println("Brute: " + missingBrute(a) + "  Hash: " + missingHash(a)
                + "  Sum: " + missingSum(a) + "  XOR: " + missingXor(a));     // 2 2 2 2
        System.out.println("Missing n: " + missingXor(new int[]{0}));        // 1
    }
}
