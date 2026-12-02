package a2z.m03_arrays.logicbuilding;

import java.util.Arrays;

/**
 * =====================================================================================
 * #97 Move Zeros to End
 * https://takeuforward.org/practice/dsa/move-zeros-to-end
 * =====================================================================================
 *
 * PROBLEM
 *   Move all zeros to the end in place, keeping the relative order of non-zero elements.
 *     Input : [3, 0, 0, 7, 2]
 *     Output: [3, 7, 2, 0, 0]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "In place?" "Must non-zero order be kept?" (Yes to both.)
 *    "Minimise writes?" (If yes, the swap version is preferred.)
 *
 * 2. Progression:
 *    "Brute: copy non-zeros into a temp array and pad with zeros, O(n) space.
 *     In place: overwrite non-zeros to the front and fill the tail with zeros.
 *     Striver's two-pointer swap does it in one pass with minimal writes."
 *
 * 3. KEY INSIGHT:
 *    "Keep a pointer j at the leftmost zero. Every non-zero found to the right jumps
 *     into j by a swap, and j advances. The zeros are pushed right as a block."
 *
 * 4. Pattern recognition: same two-pointer "slow writer / fast reader" as Remove
 *    Duplicates (#98) and Remove Element.
 *
 * 5. Approaches at a glance:
 *    | Approach                    | Time | Space |
 *    |-----------------------------|------|-------|
 *    | Temp array                  | O(n) | O(n)  |
 *    | Overwrite + fill zeros      | O(n) | O(1)  |
 *    | Two pointers swap           | O(n) | O(1)  |
 * =====================================================================================
 */
public class P097_MoveZerosToEnd {

    // =================================================================================
    // * APPROACH 1 — BRUTE: temp array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Simplest: copy every non-zero, in order, into a new array. The remaining slots
    // ?    are already zero by default in Java. Then copy it back. O(n) time and O(n)
    // ?    space, but the problem wants in place."
    //
    // * DRY RUN: temp = [3, 7, 2, 0, 0] -> copy back.
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static void moveZerosTemp(int[] nums) {
        int[] temp = new int[nums.length];          // all zeros initially
        int k = 0;
        for (int x : nums) {
            if (x != 0) temp[k++] = x;              // keep non-zeros in order
        }
        System.arraycopy(temp, 0, nums, 0, nums.length);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: overwrite non-zeros to the front, then fill zeros
    // =================================================================================
    // ? INTUITION
    // ?   Write pointer k marks where the next non-zero should go. Reading is always at
    // ?   or ahead of writing, so I never overwrite something I haven't read yet.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can do the same in place: a write index k starts at 0; for each non-zero I
    // ?    write it to nums[k] and increment k. Since k never passes the read index, I
    // ?    never lose data. After the loop, everything from k to the end becomes zero.
    // ?    O(n) time, O(1) space, though it may rewrite values that were already correct."
    //
    // * DRY RUN ([3,0,0,7,2]): writes 3 at 0, 7 at 1, 2 at 2 -> [3,7,2,7,2]; fill 3..4 -> [3,7,2,0,0]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void moveZerosOverwrite(int[] nums) {
        int k = 0;                                  // next position for a non-zero
        for (int x : nums) {
            if (x != 0) nums[k++] = x;              // compact non-zeros to the front
        }
        while (k < nums.length) nums[k++] = 0;      // the tail must be zeros
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (Striver): two pointers with swaps
    // =================================================================================
    // ? INTUITION
    // ?   j = index of the leftmost zero. Scan i from j+1. When nums[i] is non-zero, swap
    // ?   it with nums[j]. The non-zero moves left into the zero's place and the zero
    // ?   moves right. Then j+1 is the new leftmost zero, because everything between j
    // ?   and i is zeros. Order of non-zeros is preserved since they are moved in scan order.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I find the first zero and call its index j. If there's none, I'm done.
    // ?    Then I scan i from j+1 to the end. Whenever nums[i] is non-zero, I swap nums[i]
    // ?    with nums[j] and increment j. Between j and i there are only zeros, so after
    // ?    the swap j again points at the first zero. Non-zeros move left in the order I
    // ?    meet them, so their relative order is kept. One pass, O(n) time, O(1) space."
    //
    // * DRY RUN  ([3, 0, 0, 7, 2])
    //   first zero -> j = 1
    //   i | nums[i] | action          | array            | j
    //   2 |    0    | skip            | [3,0,0,7,2]      | 1
    //   3 |    7    | swap(3, 1)      | [3,7,0,0,2]      | 2
    //   4 |    2    | swap(4, 2)      | [3,7,2,0,0]      | 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: no zeros -> return early; all zeros -> unchanged.
    // =================================================================================
    static void moveZeros(int[] nums) {
        int j = -1;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == 0) {
                j = i;                              // leftmost zero
                break;
            }
        }
        if (j == -1) return;                        // no zeros -> nothing to move
        for (int i = j + 1; i < nums.length; i++) {
            if (nums[i] != 0) {
                int t = nums[i];                    // swap the non-zero into the zero slot
                nums[i] = nums[j];
                nums[j] = t;
                j++;                                // next leftmost zero
            }
        }
    }

    public static void main(String[] args) {
        int[] a = {3, 0, 0, 7, 2}, b = a.clone(), c = a.clone();
        moveZerosTemp(a);
        moveZerosOverwrite(b);
        moveZeros(c);
        System.out.println("Temp     : " + Arrays.toString(a)); // [3, 7, 2, 0, 0]
        System.out.println("Overwrite: " + Arrays.toString(b)); // [3, 7, 2, 0, 0]
        System.out.println("Swap     : " + Arrays.toString(c)); // [3, 7, 2, 0, 0]
    }
}
