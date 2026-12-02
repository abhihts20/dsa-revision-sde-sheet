package a2z.m01_beginner.basicarrays;

/**
 * =====================================================================================
 * #58 Count of odd numbers in Array
 * https://takeuforward.org/practice/dsa/count-of-odd-numbers-in-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many elements are odd.
 *     Input : [2, 9, 11, 4, 7]  ->  Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Gotcha to mention: in Java, -3 % 2 == -1 (not 1). So test "x % 2 != 0", never
 *    "x % 2 == 1", or negative odd numbers are missed.
 * 2. Approaches at a glance:
 *    | Approach        | Time | Space |
 *    |-----------------|------|-------|
 *    | x % 2 != 0      | O(n) | O(1)  |
 *    | count += x & 1  | O(n) | O(1)  |
 * =====================================================================================
 */
public class P058_CountOddNumbers {

    // =================================================================================
    // * APPROACH 1 — Modulo check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each element I check x % 2 != 0. I compare with != 0 rather than == 1
    // ?    because Java's remainder keeps the sign, so -3 % 2 is -1. O(n) time, O(1) space."
    //
    // * DRY RUN ([2, 9, 11, 4, 7]): 9, 11, 7 are odd -> 3
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int countModulo(int[] arr) {
        int count = 0;
        for (int x : arr) {
            if (x % 2 != 0) count++;                // != 0 handles negative odds
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — Bit trick: add the lowest bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The lowest bit is 1 exactly for odd numbers, including negatives in two's
    // ?    complement. So I can add x & 1 to the count without any branch."
    //
    // * DRY RUN: 2&1=0, 9&1=1, 11&1=1, 4&1=0, 7&1=1, -3&1=1 -> 4
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int countBits(int[] arr) {
        int count = 0;
        for (int x : arr) {
            count += x & 1;                         // 1 if odd, 0 if even
        }
        return count;
    }

    public static void main(String[] args) {
        int[] a = {2, 9, 11, 4, 7, -3};
        System.out.println("Modulo: " + countModulo(a)); // 4
        System.out.println("Bits  : " + countBits(a));   // 4
    }
}
