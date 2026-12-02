package a2z.m09_bitmanipulation;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #253 Single Number - II
 * https://takeuforward.org/practice/dsa/single-number---ii
 * =====================================================================================
 *
 * PROBLEM
 *   Every element appears THREE times except one. Return that one.
 *     Input : [0, 1, 0, 1, 0, 1, 99]  ->  Output: 99
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why plain XOR fails: "x ^ x ^ x = x, so triples don't cancel."
 * 2. Progression:
 *    - HashMap counts: O(n), O(n) space.
 *    - Bit counting: for each of 32 bit positions, count how many numbers have it set.
 *      count % 3 is the single number's bit. O(32n), O(1).
 *    - Sorting: triples are adjacent; check index 1, 4, 7, ... O(n log n), O(1).
 *    - Optimal: "ones and twos" bucket trick, O(n), O(1).
 * 3. KEY INSIGHT (ones/twos): "Track bits seen once (ones) and twice (twos):
 *        ones = (ones ^ x) & ~twos
 *        twos = (twos ^ x) & ~ones
 *    A bit seen a 3rd time is removed from both, so after the pass, `ones` holds exactly
 *    the bits of the single number."
 * 4. Approaches at a glance:
 *    | Approach            | Time        | Space |
 *    |---------------------|-------------|-------|
 *    | HashMap             | O(n)        | O(n)  |
 *    | Sort + step by 3    | O(n log n)  | O(1)  |
 *    | Count bits mod 3    | O(32 n)     | O(1)  |
 *    | ones / twos buckets | O(n)        | O(1)  |
 * =====================================================================================
 */
public class P253_SingleNumberII {

    // =================================================================================
    // * APPROACH 1 — HashMap counts
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count every value; return the one with count 1. O(n) time and space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int singleHash(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) if (e.getValue() == 1) return e.getKey();
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — Sort, then check in steps of 3
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After sorting, each triple occupies indices i, i+1, i+2. I check positions 1, 4,
    // ?    7, ...: if nums[i] != nums[i-1], then nums[i-1] is the single element. If no
    // ?    mismatch is found, the single is the last element. O(n log n)."
    // * DRY RUN: sorted [0,0,0,1,1,1,99] ; i=1: 0==0 ; i=4: 1==1 ; end -> last = 99
    // * COMPLEXITY: Time O(n log n), Space O(1) if sorting in place.
    // =================================================================================
    static int singleSort(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        for (int i = 1; i < a.length; i += 3) {
            if (a[i] != a[i - 1]) return a[i - 1];   // triple pattern broken here
        }
        return a[a.length - 1];
    }

    // =================================================================================
    // * APPROACH 3 — Count each bit modulo 3
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every bit position 0 to 31, I count how many numbers have that bit set. Each
    // ?    triple contributes 0 or 3, so count % 3 is exactly that bit of the single number.
    // ?    I rebuild the answer from those bits. O(32n), O(1) space, and it works for
    // ?    negatives since I rebuild all 32 bits including the sign."
    // * DRY RUN: bit 0: 1 appears 3 times (the 1s) + 99 has bit0=1 -> 4 % 3 = 1 -> set ; ...
    // * COMPLEXITY: Time O(32n), Space O(1).
    // =================================================================================
    static int singleBitCount(int[] nums) {
        int ans = 0;
        for (int bit = 0; bit < 32; bit++) {
            int cnt = 0;
            for (int x : nums) if (((x >> bit) & 1) == 1) cnt++;
            if (cnt % 3 == 1) ans |= (1 << bit);     // the single number has this bit
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: "ones" and "twos" buckets
    // =================================================================================
    // ? INTUITION
    // ?   For each bit, track how many times (mod 3) it has been seen:
    // ?     ones has the bit if seen 1 time (mod 3), twos has it if seen 2 times.
    // ?   Processing x:
    // ?     ones = (ones ^ x) & ~twos  -> add x to ones, unless the bit is already in twos
    // ?     twos = (twos ^ x) & ~ones  -> add x to twos, unless the bit just went into ones
    // ?   A bit seen the third time leaves twos and doesn't enter ones: reset to 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I maintain two masks. 'ones' holds bits seen once so far mod 3, 'twos' holds bits
    // ?    seen twice. For each number: it goes into ones if it's not in twos, and into twos
    // ?    if it was in ones before, and on the third occurrence both clear. After all
    // ?    numbers, every tripled bit is cleared and 'ones' contains exactly the single
    // ?    number's bits. O(n) time, O(1) space."
    //
    // * DRY RUN ([2, 2, 3, 2])   (binary: 2 = 10, 3 = 11)
    //   x  | ones           | twos
    //   2  | (0^2)&~0 = 2   | (0^2)&~2 = 0
    //   2  | (2^2)&~0 = 0   | (0^2)&~0 = 2
    //   3  | (0^3)&~2 = 1   | (2^3)&~1 = 0     (bit1 seen 3 times -> cleared)
    //   2  | (1^2)&~0 = 3   | (0^2)&~3 = 0
    //   final ones = 3 (binary 11) -> the single number is 3 ✓
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int single(int[] nums) {
        int ones = 0, twos = 0;
        for (int x : nums) {
            ones = (ones ^ x) & ~twos;               // seen once (mod 3)
            twos = (twos ^ x) & ~ones;               // seen twice (mod 3)
        }
        return ones;
    }

    public static void main(String[] args) {
        int[] a = {0, 1, 0, 1, 0, 1, 99};
        System.out.println(singleHash(a) + " " + singleSort(a) + " " + singleBitCount(a) + " " + single(a)); // 99 x4
        System.out.println(single(new int[]{2, 2, 3, 2}) + " " + single(new int[]{-2, -2, 1, -2}));         // 3 1
    }
}
