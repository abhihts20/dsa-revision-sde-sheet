package a2z.m01_beginner.basicrecursion;

import java.util.Arrays;

/**
 * =====================================================================================
 * #77 Reverse a String I (recursion)
 * https://takeuforward.org/practice/dsa/reverse-a-string-i
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion, reverse a char array.
 *     [a, b, c] -> [c, b, a]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursive idea: "Fix the outermost pair by swapping it, then the INNER substring is
 *    the same problem, only smaller."
 * 2. Approaches at a glance:
 *    | Approach                  | Time | Stack |
 *    |---------------------------|------|-------|
 *    | Two indices (l, r)        | O(n) | O(n)  |
 *    | One index (i, n-1-i)      | O(n) | O(n)  |
 * =====================================================================================
 */
public class P077_ReverseStringRecursive {

    // =================================================================================
    // * APPROACH 1 — Two-pointer recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "reverse(l, r) swaps s[l] and s[r], which puts the outermost pair in its final
    // ?    place, then reverses the inner part with reverse(l+1, r-1). The base case is
    // ?    l >= r: zero or one character, already reversed. n/2 calls, so O(n) time and
    // ?    O(n) stack."
    //
    // * DRY RUN ([a, b, c, d])
    //   r(0,3): swap a,d -> [d,b,c,a] -> r(1,2): swap b,c -> [d,c,b,a] -> r(2,1): stop
    //
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static void reverse(char[] s, int l, int r) {
        if (l >= r) return;                         // nothing left to swap
        char t = s[l];                              // fix the outer pair
        s[l] = s[r];
        s[r] = t;
        reverse(s, l + 1, r - 1);                   // solve the smaller inner problem
    }

    // =================================================================================
    // * APPROACH 2 — Single-index recursion (mirror = n-1-i)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I only need one parameter: position i's partner is n-1-i. Swap them and recurse
    // ?    on i+1 until i reaches the middle, n/2."
    //
    // * DRY RUN ([a,b,c,d]): i=0 swap(0,3) ; i=1 swap(1,2) ; i=2 == n/2 stop
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static void reverseSingle(char[] s, int i) {
        int n = s.length;
        if (i >= n / 2) return;                     // reached the middle
        char t = s[i];
        s[i] = s[n - 1 - i];
        s[n - 1 - i] = t;
        reverseSingle(s, i + 1);
    }

    public static void main(String[] args) {
        char[] a = "abc".toCharArray(), b = "abcd".toCharArray();
        reverse(a, 0, a.length - 1);
        reverseSingle(b, 0);
        System.out.println("Two indices: " + Arrays.toString(a)); // [c, b, a]
        System.out.println("One index  : " + Arrays.toString(b)); // [d, c, b, a]
    }
}
