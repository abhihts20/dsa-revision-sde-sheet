package a2z.m04_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #129 Count subarrays with given xor K
 * https://takeuforward.org/practice/dsa/count-subarrays-with-given-xor-k
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many contiguous subarrays have XOR exactly k.
 *     Input : nums = [5, 6, 7, 8, 9], k = 5
 *     Output: 2   ([5] and [5, 6, 7, 8, 9])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Relation to #128: "Exactly the 'count subarrays with sum k' pattern, with XOR in
 *    place of addition. XOR is its own inverse, which is what makes it work."
 *
 * 2. KEY INSIGHT:
 *    "Let X = prefix XOR up to j (nums[0] ^ ... ^ nums[j]) and P = prefix XOR up to an
 *     earlier index i (nums[0] ^ ... ^ nums[i]), with i < j. XOR-ing X with P cancels the
 *     shared part nums[0..i] (because v ^ v = 0), leaving only nums[i+1..j]:
 *         xor(i+1..j) = X ^ P.
 *     We want X ^ P = k. XOR both sides with X: P = X ^ k. So the number of subarrays
 *     ending at j with XOR k = the number of earlier prefixes equal to X ^ k.
 *     Example: nums = [4, 2, 2, 6, 4], k = 6. Prefix XORs: 4, 6, 4, 2, 6.
 *       j=1: X=6, look for 6^6=0 -> seeded once -> [4,2]
 *       j=2: X=4, look for 4^6=2 -> none
 *       j=3: X=2, look for 2^6=4 -> seen twice (i=0, i=2) -> [2,2,6] and [6]
 *       j=4: X=6, look for 0 -> seeded once -> [4,2,2,6,4]           total 4."
 *
 * 3. Approaches at a glance:
 *    | Approach                    | Time   | Space |
 *    |-----------------------------|--------|-------|
 *    | All subarrays (3 loops)     | O(n^3) | O(1)  |
 *    | Running xor (2 loops)       | O(n^2) | O(1)  |
 *    | Prefix xor + count map      | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P129_CountSubarraysXorK {

    // =================================================================================
    // * APPROACH 1 — BRUTE: XOR every subarray from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I enumerate every subarray and XOR its elements with a third loop, counting
    // ?    those equal to k. O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static int countBrute(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i; j < nums.length; j++) {
                int x = 0;
                for (int t = i; t <= j; t++) x ^= nums[t];
                if (x == k) cnt++;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: running XOR per start
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For a fixed start I extend the end and keep a running XOR, which removes the
    // ?    third loop: O(n^2)."
    //
    // * DRY RUN ([5,6,7,8,9], k=5)
    //   i=0: 5✓, 3, 4, 12, 5✓ ; i=1: 6, 1, 9, 0 ; i=2: 7, 15, 6 ; i=3: 8, 1 ; i=4: 9  -> 2
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBetter(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            int x = 0;
            for (int j = i; j < nums.length; j++) {
                x ^= nums[j];                        // xor of nums[i..j]
                if (x == k) cnt++;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: prefix XOR + HashMap of counts
    // =================================================================================
    // ? INTUITION
    // ?   xr = prefix XOR up to j. A subarray (i+1..j) has XOR k iff prefixXor(i) = xr ^ k
    // ?   (XOR both sides of xr ^ P = k with k and P). So add count[xr ^ k], then record
    // ?   xr. Seed count[0] = 1 for subarrays starting at index 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same technique as counting subarrays with a given sum. I maintain a running
    // ?    prefix XOR and a map from prefix-XOR value to its frequency, starting with
    // ?    {0: 1}. For the current prefix XOR xr, a subarray ending here has XOR k exactly
    // ?    when the prefix before it equals xr XOR k, because XOR cancels itself. So I add
    // ?    the count of xr ^ k, then record xr. One pass, O(n) time, O(n) space."
    //
    // * DRY RUN (nums = [5, 6, 7, 8, 9], k = 5)    map = {0:1}
    //   j | x | xr | xr^k | map[xr^k] | ans | record xr
    //   0 | 5 |  5 |  0   |     1     |  1  | {0:1, 5:1}
    //   1 | 6 |  3 |  6   |     0     |  1  | {.., 3:1}
    //   2 | 7 |  4 |  1   |     0     |  1  | {.., 4:1}
    //   3 | 8 | 12 |  9   |     0     |  1  | {.., 12:1}
    //   4 | 9 |  5 |  0   |     1     |  2  | {.., 5:2}
    //   answer 2  ([5] and [5,6,7,8,9])
    //
    // * COMPLEXITY: Time O(n) average, Space O(n).
    // =================================================================================
    static int countPrefixXor(int[] nums, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        count.put(0, 1);                             // empty prefix
        int xr = 0, ans = 0;
        for (int x : nums) {
            xr ^= x;                                 // prefix xor up to here
            ans += count.getOrDefault(xr ^ k, 0);    // earlier prefixes P with xr ^ P == k
            count.merge(xr, 1, Integer::sum);
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {5, 6, 7, 8, 9};
        System.out.println("Brute : " + countBrute(a, 5));     // 2
        System.out.println("Better: " + countBetter(a, 5));    // 2
        System.out.println("Prefix: " + countPrefixXor(a, 5)); // 2
        int[] b = {4, 2, 2, 6, 4};
        System.out.println("Classic [4,2,2,6,4], k=6: " + countPrefixXor(b, 6)); // 4
    }
}
