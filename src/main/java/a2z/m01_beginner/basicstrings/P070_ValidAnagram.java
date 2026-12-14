package a2z.m01_beginner.basicstrings;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #70 Valid Anagram
 * https://takeuforward.org/practice/dsa/valid-anagram
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if t is an anagram of s (same characters with the same counts).
 *     "listen","silent" -> true ; "rat","car" -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Only lowercase a-z?" (Then a 26-int array works. For Unicode, use a
 *    HashMap.)
 * 2. Progression: "Sort both and compare: O(n log n). Count characters: O(n)."
 * 3. KEY INSIGHT: "Anagrams have identical character frequency vectors. One array:
 *    +1 for s, -1 for t; all zeros at the end means anagram."
 * 4. Approaches at a glance:
 *    | Approach            | Time       | Space |
 *    |---------------------|------------|-------|
 *    | Sort & compare      | O(n log n) | O(n)  |
 *    | HashMap counts      | O(n)       | O(k)  |
 *    | int[26] counts      | O(n)       | O(1)  |
 * =====================================================================================
 */
public class P070_ValidAnagram {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort both strings and compare
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Anagrams become identical once their characters are sorted. I sort both char
    // ?    arrays and compare. O(n log n) time, O(n) space for the arrays."
    // * DRY RUN: "listen" -> "eilnst", "silent" -> "eilnst" -> equal
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static boolean isAnagramSort(String s, String t) {
        if (s.length() != t.length()) return false;
        char[] a = s.toCharArray(), b = t.toCharArray();
        Arrays.sort(a);
        Arrays.sort(b);
        return Arrays.equals(a, b);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER (general alphabet): HashMap counts
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count the characters of s in a HashMap, then for each character of t I
    // ?    decrement its count. If any count would go below zero, t has an extra character,
    // ?    so false. With equal lengths and no negatives, all counts end at zero. This
    // ?    handles any character set."
    //
    // * DRY RUN (s = "listen", t = "silent")
    //   Lengths match (6 and 6), so the counting starts.
    //   After counting s: {l=1, i=1, s=1, t=1, e=1, n=1}
    //   Then t is spent against that map, one character at a time:
    //    c  | count before | left = before - 1 | map after
    //   's' |      1       |        0          | {l=1, i=1, s=0, t=1, e=1, n=1}
    //   'i' |      1       |        0          | {l=1, i=0, s=0, t=1, e=1, n=1}
    //   'l' |      1       |        0          | {l=0, i=0, s=0, t=1, e=1, n=1}
    //   'e' |      1       |        0          | {l=0, i=0, s=0, t=0, e=1, n=1} -> e=0
    //   'n' |      1       |        0          | all six now 0
    //   't' |      1       |        0          | all six now 0
    //   No count ever went negative -> return true.
    //   ("rat" vs "car": 'c' is absent from the map, so left = 0 - 1 = -1 and it
    //   returns false immediately, without finishing the scan.)
    //
    // * COMPLEXITY: Time O(n), Space O(k).
    // =================================================================================
    static boolean isAnagramMap(String s, String t) {
        if (s.length() != t.length()) return false;
        Map<Character, Integer> cnt = new HashMap<>();
        for (char c : s.toCharArray()) cnt.merge(c, 1, Integer::sum);
        for (char c : t.toCharArray()) {
            int left = cnt.getOrDefault(c, 0) - 1;
            if (left < 0) return false;             // t uses c more often than s
            cnt.put(c, left);
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (lowercase): one int[26]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For lowercase letters I use a single 26-size array. In one loop, I increment for
    // ?    s's character and decrement for t's character at the same index. At the end,
    // ?    every count must be zero. O(n) time, O(1) space."
    //
    // * DRY RUN ("rat","car")
    //   r:+1 c:-1 ; a:+1 a:-1 ; t:+1 r:-1  -> counts t=+1, c=-1 -> not all zero -> false
    //
    // * COMPLEXITY: Time O(n), Space O(26) = O(1).
    // =================================================================================
    static boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) return false;
        int[] cnt = new int[26];
        for (int i = 0; i < s.length(); i++) {
            cnt[s.charAt(i) - 'a']++;               // s adds
            cnt[t.charAt(i) - 'a']--;               // t removes
        }
        for (int c : cnt) {
            if (c != 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Sort   : " + isAnagramSort("listen", "silent")); // true
        System.out.println("HashMap: " + isAnagramMap("listen", "silent"));  // true
        System.out.println("int[26]: " + isAnagram("listen", "silent") + " " + isAnagram("rat", "car")); // true false
    }
}
